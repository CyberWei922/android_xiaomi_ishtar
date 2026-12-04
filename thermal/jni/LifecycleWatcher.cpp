/* Copyright (C) 2026 The Ishtar Device Project
 * SPDX-License-Identifier: Apache-2.0
 */
#include <jni.h>
#include <stdint.h>
#include <sys/system_properties.h>

extern "C" JNIEXPORT void JNICALL
Java_com_android_server_ishtar_thermal_LifecycleWatcher_watch(
        JNIEnv* env, jclass, jobject onSignal) {
    if (onSignal == nullptr) return;
    jclass callbackClass = env->GetObjectClass(onSignal);
    jmethodID run = env->GetMethodID(callbackClass, "run", "()V");
    env->DeleteLocalRef(callbackClass);
    if (run == nullptr) return;

    const prop_info* info = nullptr;
    while (info == nullptr) {
        // Read the global serial before find: creation between find and wait is not lost.
        uint32_t serial = __system_property_area_serial();
        info = __system_property_find("sys.ishtar.thermal.daemon_generation");
        if (info == nullptr && !__system_property_wait(nullptr, serial, &serial, nullptr)) return;
    }
    uint32_t serial = __system_property_serial(info);
    env->CallVoidMethod(onSignal, run);
    if (env->ExceptionCheck()) return;
    while (__system_property_wait(info, serial, &serial, nullptr)) {
        env->CallVoidMethod(onSignal, run);
        if (env->ExceptionCheck()) return;
    }
}
