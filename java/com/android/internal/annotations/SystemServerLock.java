/*
 * Copyright (C) 2026 The Android Open Source Project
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

package com.android.internal.annotations;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.LOCAL_VARIABLE;
import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.RetentionPolicy.SOURCE;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;

/**
 * Denotes a lock that is used within the system server. To prevent deadlocks,
 * any code that acquires multiple locks annotated with {@code @SystemServerLock}
 * must acquire them in strictly increasing order based on the {@link #order()}
 * value.
 *
 * @hide
 */
@Retention(SOURCE)
@Target({FIELD, LOCAL_VARIABLE, METHOD})
public @interface SystemServerLock {
    /**
     * The acquisition order for this lock. When multiple locks are acquired,
     * they must be acquired in strictly increasing order.
     */
    @Index int order();

    // LINT.IfChange
    public @interface Index {
        int DEVICE_POLICY_MANAGER_SERVICE = 1;
        int ACTIVITY_MANAGER_SERVICE_GLOBAL = 2;
        int WINDOW_MANAGER_SERVICE = 3;
        int DISPLAY_MANAGER_SERVICE = 4;
        int DISPLAY_MANAGER_SERVICE_SYNC_ROOT = 5;
        int DISPLAY_POWER_CONTROLLER = 6;
        int PHONE_WINDOW_MANAGER = 7;
        int MOUNT_SERVICE_CONNECTOR = 8;
        int MOUNT_SERVICE = 9;
        int PACKAGE_MANAGER_SERVICE_INSTALL = 10;
        int PACKAGE_MANAGER_SERVICE_TRACED = 11;
        int PACKAGE_MANAGER_SERVICE = 12;
        int USER_MANAGER_SERVICE_USER = 13;
        int USER_MANAGER_SERVICE_RESTRICTIONS = 14;
        int USER_MANAGER_SERVICE_APP_RESTRICTIONS = 15;
        int POWER_MANAGER_SERVICE = 16;
        int APP_OPS_SERVICE = 17;
        int VIRTUAL_DEVICE_MANAGER = 18;
        int VIRTUAL_DEVICE_MANAGER_DEVICE = 19;
    }
    // LINT.ThenChange(/services/core/java/com/android/server/LockGuard.java)
}
