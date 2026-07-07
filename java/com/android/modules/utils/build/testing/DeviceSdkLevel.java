/*
 * Copyright (C) 2021 The Android Open Source Project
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

package com.android.modules.utils.build.testing;

import androidx.annotation.ChecksSdkIntAtLeast;
import androidx.annotation.NonNull;

import com.android.tradefed.device.DeviceNotAvailableException;
import com.android.tradefed.device.DeviceProperties;
import com.android.tradefed.device.ITestDevice;

/**
 * Utility class to check device SDK level from a host side test.
 */
public final class DeviceSdkLevel {

    private final ITestDevice device;

    public DeviceSdkLevel(ITestDevice device) {
        this.device = device;
    }

    /** Checks if the device is running on a release version of Android R or newer. */
    public boolean isDeviceAtLeastR() throws DeviceNotAvailableException {
        return device.getApiLevel() >= 30;
    }

    /** Checks if the device is running on a release version of Android S or newer. */
    public boolean isDeviceAtLeastS() throws DeviceNotAvailableException {
        return device.getApiLevel() >= 31;
    }

    /** Checks if the device is running on a release version of Android T or newer. */
    public boolean isDeviceAtLeastT() throws DeviceNotAvailableException {
        return device.getApiLevel() >= 33;
    }

    /** Checks if the device is running on a release version of Android U or newer. */
    public boolean isDeviceAtLeastU() throws DeviceNotAvailableException {
        return device.getApiLevel() >= 34;
    }

    /** Checks if the device is running on a release version of Android V or newer. */
    public boolean isDeviceAtLeastV() throws DeviceNotAvailableException {
        return device.getApiLevel() >= 35;
    }

    /** Checks if the device is running on a release version of Android B or newer. */
    public boolean isDeviceAtLeastB() throws DeviceNotAvailableException {
        return device.getApiLevel() >= 36;
    }

    /** Checks if the device is running on a release version of Android C or newer. */
    public boolean isDeviceAtLeastC() throws DeviceNotAvailableException {
        return device.getApiLevel() >= 37;
    }
}
