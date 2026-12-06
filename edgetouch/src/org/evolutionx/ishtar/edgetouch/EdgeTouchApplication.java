package org.evolutionx.ishtar.edgetouch;

import android.app.Application;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Handler;
import android.os.Looper;

public class EdgeTouchApplication extends Application {
    private static final long RESUME_SYNC_DELAY_MS = 180L;

    private final Handler mHandler = new Handler(Looper.getMainLooper());
    private final Runnable mSyncRunnable = EdgeTouchController::syncToHardware;

    private final BroadcastReceiver mScreenReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (Intent.ACTION_SCREEN_ON.equals(intent.getAction())
                    || Intent.ACTION_USER_PRESENT.equals(intent.getAction())) {
                mHandler.removeCallbacks(mSyncRunnable);
                mHandler.postDelayed(mSyncRunnable, RESUME_SYNC_DELAY_MS);
            }
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();
        EdgeTouchController.ensureDefaults();
        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_SCREEN_ON);
        filter.addAction(Intent.ACTION_USER_PRESENT);
        registerReceiver(mScreenReceiver, filter);
    }
}
