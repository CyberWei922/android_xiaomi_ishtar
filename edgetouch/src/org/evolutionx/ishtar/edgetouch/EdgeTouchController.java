package org.evolutionx.ishtar.edgetouch;

import android.os.SystemProperties;
import android.util.Log;

import java.util.concurrent.atomic.AtomicInteger;

public final class EdgeTouchController {
    private static final String TAG = "IshtarEdgeTouch";

    private static final String PROP_ENABLE = "persist.sys.ishtar.edgetouch.enable";
    private static final String PROP_AREA = "persist.sys.ishtar.edgetouch.area";
    private static final String PROP_SYNC = "sys.ishtar.edgetouch.sync";

    public static final boolean DEFAULT_ENABLED = true;
    public static final String DEFAULT_AREA = "30";

    private static final AtomicInteger sSyncSeq = new AtomicInteger(1);

    private EdgeTouchController() {}

    public static boolean isEnabled() {
        String val = SystemProperties.get(PROP_ENABLE, "");
        if ("0".equals(val)) {
            return false;
        }
        if ("1".equals(val)) {
            return true;
        }
        return DEFAULT_ENABLED;
    }

    public static String getArea() {
        String val = SystemProperties.get(PROP_AREA, "");
        if ("20".equals(val) || "30".equals(val) || "45".equals(val) || "60".equals(val)) {
            return val;
        }
        return DEFAULT_AREA;
    }

    public static void ensureDefaults() {
        if (SystemProperties.get(PROP_ENABLE, "").isEmpty()) {
            setPropSafe(PROP_ENABLE, DEFAULT_ENABLED ? "1" : "0");
        }
        if (SystemProperties.get(PROP_AREA, "").isEmpty()) {
            setPropSafe(PROP_AREA, DEFAULT_AREA);
        }
        syncToHardware();
    }

    public static void setEnabled(boolean enabled) {
        setPropSafe(PROP_ENABLE, enabled ? "1" : "0");
        syncToHardware();
    }

    public static void setArea(String area) {
        if (!"20".equals(area) && !"30".equals(area) && !"45".equals(area) && !"60".equals(area)) {
            area = DEFAULT_AREA;
        }
        setPropSafe(PROP_AREA, area);
        syncToHardware();
    }

    public static void syncToHardware() {
        setPropSafe(PROP_SYNC, String.valueOf(sSyncSeq.incrementAndGet()));
    }

    private static void setPropSafe(String key, String value) {
        try {
            SystemProperties.set(key, value);
        } catch (RuntimeException e) {
            Log.e(TAG, "Failed to set property " + key + "=" + value, e);
        }
    }
}
