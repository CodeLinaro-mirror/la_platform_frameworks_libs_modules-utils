/*
 * Copyright (C) 2019 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.modules.utils.testing;

import static android.provider.DeviceConfig.OnPropertiesChangedListener;

import static com.google.common.truth.Truth.assertThat;

import static org.junit.Assume.assumeTrue;

import android.platform.test.annotations.Presubmit;
import android.provider.DeviceConfig;
import android.provider.DeviceConfig.BadConfigException;
import android.provider.DeviceConfig.Properties;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.filters.SmallTest;
import androidx.test.runner.AndroidJUnit4;

import com.android.modules.utils.build.SdkLevel;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/** Tests that ensure appropriate settings are backed up. */
@Presubmit
@RunWith(AndroidJUnit4.class)
@SmallTest
public class TestableDeviceConfigTest {
    private static final String sNamespace = "namespace1";
    private static final String sKey = "key1";
    private static final String sValue = "value1";
    private static final long WAIT_FOR_PROPERTY_CHANGE_TIMEOUT_MILLIS = 2000; // 2 sec
    private static final String MIXED_CASE_KEY = "Key_With_Mixed_Case";
    private static final String LOWER_CASE_KEY = "key_with_mixed_case";

    @Rule
    public TestableDeviceConfig.TestableDeviceConfigRule
            mTestableDeviceConfig = new TestableDeviceConfig.TestableDeviceConfigRule();

    @Test
    public void getProperty_empty() {
        String result = DeviceConfig.getProperty(sNamespace, sKey);
        assertThat(result).isNull();
    }

    @Test
    public void setAndGetProperty_sameNamespace() {
        DeviceConfig.setProperty(sNamespace, sKey, sValue, false);
        String result = DeviceConfig.getProperty(sNamespace, sKey);
        assertThat(result).isEqualTo(sValue);
    }

    @Test
    public void setAndGetProperty_differentNamespace() {
        String newNamespace = "namespace2";
        DeviceConfig.setProperty(sNamespace, sKey, sValue, false);
        String result = DeviceConfig.getProperty(newNamespace, sKey);
        assertThat(result).isNull();
    }

    @Test
    public void setAndGetProperty_multipleNamespaces() {
        String newNamespace = "namespace2";
        String newValue = "value2";
        DeviceConfig.setProperty(sNamespace, sKey, sValue, false);
        DeviceConfig.setProperty(newNamespace, sKey, newValue, false);
        String result = DeviceConfig.getProperty(sNamespace, sKey);
        assertThat(result).isEqualTo(sValue);
        result = DeviceConfig.getProperty(newNamespace, sKey);
        assertThat(result).isEqualTo(newValue);
    }

    @Test
    public void setAndGetProperty_overrideValue() {
        String newValue = "value2";
        DeviceConfig.setProperty(sNamespace, sKey, sValue, false);
        DeviceConfig.setProperty(sNamespace, sKey, newValue, false);
        String result = DeviceConfig.getProperty(sNamespace, sKey);
        assertThat(result).isEqualTo(newValue);
    }

    @Test
    public void setProperties() throws BadConfigException {
        // api only present on T
        assumeTrue(SdkLevel.isAtLeastT());
        String newKey = "key2";
        String newValue = "value2";
        DeviceConfig.setProperties(new Properties.Builder(sNamespace).setString(sKey,
                sValue).setString(newKey, newValue).build());
        assertThat(DeviceConfig.getProperty(sNamespace, sKey)).isEqualTo(sValue);
        assertThat(DeviceConfig.getProperty(sNamespace, newKey)).isEqualTo(newValue);
    }

    @Test
    public void deleteProperty() {
        // api only present on T
        assumeTrue(SdkLevel.isAtLeastT());

        DeviceConfig.setProperty(sNamespace, sKey, sValue, false);
        assertThat(DeviceConfig.getProperty(sNamespace, sKey)).isEqualTo(sValue);
        DeviceConfig.deleteProperty(sNamespace, sKey);
        assertThat(DeviceConfig.getProperty(sNamespace, sKey)).isNull();
        String newNamespace = "namespace2";
        String newValue = "value2";
        DeviceConfig.setProperty(newNamespace, sKey, newValue, false);
        assertThat(DeviceConfig.getProperty(newNamespace, sKey)).isEqualTo(newValue);
        DeviceConfig.deleteProperty(newNamespace, sKey);
        assertThat(DeviceConfig.getProperty(newNamespace, sKey)).isNull();
    }

    @Test
    public void getProperties_empty() {
        assumeSupportsGetProperties();
        String newKey = "key2";
        String newValue = "value2";
        DeviceConfig.setProperty(sNamespace, sKey, sValue, false);
        Properties properties = DeviceConfig.getProperties(sNamespace);
        assertThat(properties.getString(sKey, null)).isEqualTo(sValue);
        assertThat(properties.getString(newKey, null)).isNull();

        DeviceConfig.setProperty(sNamespace, newKey, newValue, false);
        properties = DeviceConfig.getProperties(sNamespace);
        assertThat(properties.getString(sKey, null)).isEqualTo(sValue);
        assertThat(properties.getString(newKey, null)).isEqualTo(newValue);

    }

    @Test
    public void getProperties() {
        assumeSupportsGetProperties();
        Properties properties = DeviceConfig.getProperties(sNamespace, sKey);
        assertThat(properties.getString(sKey, null)).isNull();

        DeviceConfig.setProperty(sNamespace, sKey, sValue, false);
        properties = DeviceConfig.getProperties(sNamespace, sKey);
        assertThat(properties.getString(sKey, null)).isEqualTo(sValue);

        String newKey = "key2";
        String newValue = "value2";
        DeviceConfig.setProperty(sNamespace, newKey, newValue, false);
        properties = DeviceConfig.getProperties(sNamespace, sKey, newKey);
        assertThat(properties.getString(sKey, null)).isEqualTo(sValue);
        assertThat(properties.getString(newKey, null)).isEqualTo(newValue);

        String unsetKey = "key3";
        properties = DeviceConfig.getProperties(sNamespace, newKey, unsetKey);
        assertThat(properties.getKeyset()).containsExactly(newKey, unsetKey);
        assertThat(properties.getString(newKey, null)).isEqualTo(newValue);
        assertThat(properties.getString(unsetKey, null)).isNull();
    }

    @Test
    public void testListener_setProperty() throws InterruptedException {
        CountDownLatch countDownLatch = new CountDownLatch(1);

        OnPropertiesChangedListener changeListener = (properties) -> {
            assertThat(properties.getNamespace()).isEqualTo(sNamespace);
            assertThat(properties.getKeyset()).containsExactly(sKey);
            assertThat(properties.getString(sKey, "bogus_value")).isEqualTo(sValue);
            assertThat(properties.getString("bogus_key", "bogus_value")).isEqualTo("bogus_value");
            countDownLatch.countDown();
        };
        try {
            DeviceConfig.addOnPropertiesChangedListener(sNamespace,
                    ApplicationProvider.getApplicationContext().getMainExecutor(), changeListener);
            DeviceConfig.setProperty(sNamespace, sKey, sValue, false);
            assertThat(countDownLatch.await(
                    WAIT_FOR_PROPERTY_CHANGE_TIMEOUT_MILLIS, TimeUnit.MILLISECONDS)).isTrue();
        } finally {
            DeviceConfig.removeOnPropertiesChangedListener(changeListener);
        }
    }

    @Test
    public void testListener_setProperties() throws BadConfigException, InterruptedException {
        // api only present on T
        assumeTrue(SdkLevel.isAtLeastT());
        CountDownLatch countDownLatch = new CountDownLatch(1);
        String newKey = "key2";
        String newValue = "value2";

        OnPropertiesChangedListener changeListener = (properties) -> {
            assertThat(properties.getNamespace()).isEqualTo(sNamespace);
            assertThat(properties.getKeyset()).containsExactly(sKey, newKey);
            assertThat(properties.getString(sKey, "bogus_value")).isEqualTo(sValue);
            assertThat(properties.getString(newKey, "bogus_value")).isEqualTo(newValue);
            assertThat(properties.getString("bogus_key", "bogus_value")).isEqualTo("bogus_value");
            countDownLatch.countDown();
        };
        try {
            DeviceConfig.addOnPropertiesChangedListener(sNamespace,
                    ApplicationProvider.getApplicationContext().getMainExecutor(), changeListener);
            DeviceConfig.setProperties(new Properties.Builder(sNamespace).setString(sKey,
                    sValue).setString(newKey, newValue).build());
            assertThat(countDownLatch.await(
                    WAIT_FOR_PROPERTY_CHANGE_TIMEOUT_MILLIS, TimeUnit.MILLISECONDS)).isTrue();
        } finally {
            DeviceConfig.removeOnPropertiesChangedListener(changeListener);
        }
    }

    @Test
    public void testListener_deleteProperty() throws InterruptedException {
        // api only present on T
        assumeTrue(SdkLevel.isAtLeastT());
        CountDownLatch countDownLatch = new CountDownLatch(1);

        OnPropertiesChangedListener changeListener = (properties) -> {
            assertThat(properties.getNamespace()).isEqualTo(sNamespace);
            assertThat(properties.getKeyset()).containsExactly(sKey);
            assertThat(properties.getString(sKey, "bogus_value")).isEqualTo("bogus_value");
            assertThat(properties.getString("bogus_key", "bogus_value")).isEqualTo("bogus_value");
            countDownLatch.countDown();
        };
        try {
            DeviceConfig.addOnPropertiesChangedListener(sNamespace,
                    ApplicationProvider.getApplicationContext().getMainExecutor(), changeListener);
            DeviceConfig.deleteProperty(sNamespace, sKey);
            assertThat(countDownLatch.await(
                    WAIT_FOR_PROPERTY_CHANGE_TIMEOUT_MILLIS, TimeUnit.MILLISECONDS)).isTrue();
        } finally {
            DeviceConfig.removeOnPropertiesChangedListener(changeListener);
        }
    }

    @Test
    public void testGetPropertyChangeListeners() {
        // Initially empty
        assertThat(mTestableDeviceConfig.getFixture().getPropertyChangeListeners(sNamespace))
                .isEmpty();

        OnPropertiesChangedListener listener1 = (properties) -> {};
        OnPropertiesChangedListener listener2 = (properties) -> {};

        // Register listener1
        DeviceConfig.addOnPropertiesChangedListener(sNamespace,
                ApplicationProvider.getApplicationContext().getMainExecutor(), listener1);

        assertThat(mTestableDeviceConfig.getFixture().getPropertyChangeListeners(sNamespace))
                .containsExactly(listener1);

        // Register listener2 on same namespace
        DeviceConfig.addOnPropertiesChangedListener(sNamespace,
                ApplicationProvider.getApplicationContext().getMainExecutor(), listener2);

        assertThat(mTestableDeviceConfig.getFixture().getPropertyChangeListeners(sNamespace))
                .containsExactly(listener1, listener2);

        // Register listener on different namespace
        String otherNamespace = "other_namespace";
        OnPropertiesChangedListener otherListener = (properties) -> {};
        DeviceConfig.addOnPropertiesChangedListener(otherNamespace,
                ApplicationProvider.getApplicationContext().getMainExecutor(), otherListener);

        // Querying sNamespace should still only return listener1 and listener2
        assertThat(mTestableDeviceConfig.getFixture().getPropertyChangeListeners(sNamespace))
                .containsExactly(listener1, listener2);
        // Querying otherNamespace should return otherListener
        assertThat(mTestableDeviceConfig.getFixture().getPropertyChangeListeners(otherNamespace))
                .containsExactly(otherListener);

        // Remove listener1
        DeviceConfig.removeOnPropertiesChangedListener(listener1);
        assertThat(mTestableDeviceConfig.getFixture().getPropertyChangeListeners(sNamespace))
                .containsExactly(listener2);

        // Remove listener2
        DeviceConfig.removeOnPropertiesChangedListener(listener2);
        assertThat(mTestableDeviceConfig.getFixture().getPropertyChangeListeners(sNamespace))
                .isEmpty();
    }

    @Test
    public void testSetAndGetProperty_caseSensitive() {
        mTestableDeviceConfig.getFixture().doNotLowerCaseKeyNames();
        DeviceConfig.setProperty(sNamespace, MIXED_CASE_KEY, sValue, false);

        // Reading with exact case should work
        assertThat(DeviceConfig.getProperty(sNamespace, MIXED_CASE_KEY)).isEqualTo(sValue);

        // Reading with different case should return null (unlike default behavior)
        assertThat(DeviceConfig.getProperty(sNamespace, LOWER_CASE_KEY)).isNull();
    }

    @Test
    public void testGetProperties_caseSensitive() {
        assumeSupportsGetProperties();
        mTestableDeviceConfig.getFixture().doNotLowerCaseKeyNames();
        DeviceConfig.setProperty(sNamespace, MIXED_CASE_KEY, sValue, false);

        Properties properties = DeviceConfig.getProperties(sNamespace);

        // Keyset should contain the exact case
        assertThat(properties.getKeyset()).containsExactly(MIXED_CASE_KEY);

        // getString with exact case should work
        assertThat(properties.getString(MIXED_CASE_KEY, null)).isEqualTo(sValue);

        // getString with different case should return null (unlike default behavior)
        assertThat(properties.getString(LOWER_CASE_KEY, null)).isNull();
    }

    @Test
    public void testListener_caseSensitive() throws InterruptedException {
        mTestableDeviceConfig.getFixture().doNotLowerCaseKeyNames();
        CountDownLatch countDownLatch = new CountDownLatch(1);

        OnPropertiesChangedListener changeListener = (properties) -> {
            assertThat(properties.getNamespace()).isEqualTo(sNamespace);

            // Keyset should contain the exact case
            assertThat(properties.getKeyset()).containsExactly(MIXED_CASE_KEY);

            // getString with exact case should work
            assertThat(properties.getString(MIXED_CASE_KEY, null)).isEqualTo(sValue);

            // getString with different case should return null
            assertThat(properties.getString(LOWER_CASE_KEY, null)).isNull();

            countDownLatch.countDown();
        };
        try {
            DeviceConfig.addOnPropertiesChangedListener(sNamespace,
                    ApplicationProvider.getApplicationContext().getMainExecutor(), changeListener);
            DeviceConfig.setProperty(sNamespace, MIXED_CASE_KEY, sValue, false);
            assertThat(countDownLatch.await(
                    WAIT_FOR_PROPERTY_CHANGE_TIMEOUT_MILLIS, TimeUnit.MILLISECONDS)).isTrue();
        } finally {
            DeviceConfig.removeOnPropertiesChangedListener(changeListener);
        }
    }

    private static void assumeSupportsGetProperties() {
        assumeTrue("DeviceConfig.getProperties() is only available on R+",
                SdkLevel.isAtLeastR());
    }
}


