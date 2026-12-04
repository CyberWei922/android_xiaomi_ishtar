/* Copyright (C) 2026 The Ishtar Device Project
 * SPDX-License-Identifier: Apache-2.0
 */
package com.android.server.ishtar.thermal;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/** Device policy only; Android game modes and Xiaomi thermal IDs are distinct. */
final class ThermalProfilePolicy {
    static final int NORMAL = 0;
    static final int MGAME = 19;
    private static final Pattern PACKAGE = Pattern.compile(
            "[a-zA-Z0-9_]+(?:\\.[a-zA-Z0-9_]+)+");

    static final class Task {
        final int userId;
        final int displayId;
        final boolean visible;
        final boolean focused;
        final boolean home;
        final int mode;

        Task(int userId, int displayId, boolean visible, boolean focused, boolean home,
                int mode) {
            this.userId = userId;
            this.displayId = displayId;
            this.visible = visible;
            this.focused = focused;
            this.home = home;
            this.mode = mode;
        }
    }

    static int select(boolean interactive, boolean unlocked, boolean saver, boolean call,
            boolean ready, int user, List<Task> tasks) {
        if (!ready || !interactive || !unlocked || saver || call || tasks == null) {
            return NORMAL;
        }
        boolean game = false;
        for (Task task : tasks) {
            if (task == null) return NORMAL;
            if (!task.visible || task.displayId != 0 || task.userId != user) continue;
            if (task.home) {
                if (task.focused) return NORMAL;
                continue;
            }
            // Battery mode and visible non-games take priority over game performance.
            if (task.mode != 1 && task.mode != 2 && task.mode != 4) return NORMAL;
            game = true;
        }
        return game ? MGAME : NORMAL;
    }

    static Map<String, Integer> parseGames(String raw) {
        Map<String, Integer> result = new HashMap<>();
        if (raw == null) return result;
        for (String entry : raw.split(";")) {
            String[] pair = entry.split("=", 2);
            if (pair.length != 2) continue;
            String name = pair[0].trim();
            if (!PACKAGE.matcher(name).matches()) continue;
            try {
                int mode = Integer.parseInt(pair[1].trim());
                if (mode >= 1 && mode <= 4) result.put(name, mode);
            } catch (NumberFormatException ignored) {
                // Malformed settings never activate a package.
            }
        }
        return result;
    }

    static Set<String> parseDenied(String raw) {
        Set<String> result = new HashSet<>();
        if (raw == null) return result;
        for (String entry : raw.split(";")) {
            String name = entry.trim();
            if (PACKAGE.matcher(name).matches()) result.add(name);
        }
        return result;
    }

    static int modeForPackage(String name, boolean category, int mode,
            Map<String, Integer> games, Set<String> denied, boolean autoDetect) {
        if (name == null || !PACKAGE.matcher(name).matches() || denied.contains(name)) return 0;
        Integer preferred = games.get(name);
        if (preferred == null && (!autoDetect || !category)) return 0;
        if (mode == 3 || (preferred != null && preferred == 3)) return 3;
        if (mode >= 1 && mode <= 4) return mode;
        return preferred != null ? preferred : 1;
    }
}
