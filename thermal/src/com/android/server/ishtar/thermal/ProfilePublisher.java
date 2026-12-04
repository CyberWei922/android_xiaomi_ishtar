/* Copyright (C) 2026 The Ishtar Device Project
 * SPDX-License-Identifier: Apache-2.0
 */
package com.android.server.ishtar.thermal;

import java.util.function.IntConsumer;

/** Deduplicate successful requests, but permit explicit boot/daemon replay. */
final class ProfilePublisher {
    private int mLastPublished = -1;

    boolean publish(int profile, boolean force, IntConsumer writer) {
        if (profile != ThermalProfilePolicy.NORMAL && profile != ThermalProfilePolicy.MGAME) {
            throw new IllegalArgumentException("Unsupported thermal profile: " + profile);
        }
        if (!force && profile == mLastPublished) return false;
        writer.accept(profile);
        mLastPublished = profile;
        return true;
    }
}
