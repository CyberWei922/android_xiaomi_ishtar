/* Copyright (C) 2026 The Ishtar Device Project
 * SPDX-License-Identifier: Apache-2.0
 */
package com.android.server.ishtar.thermal;

/** Blocks a dedicated daemon thread on the init-owned property's serial changes. */
final class LifecycleWatcher {
    static native void watch(Runnable onSignal);
}
