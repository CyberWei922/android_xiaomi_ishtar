/* Copyright (C) 2026 The Ishtar Device Project
 * SPDX-License-Identifier: Apache-2.0
 */
package com.android.server.ishtar.thermal;

import android.app.ActivityManager;
import android.app.ActivityTaskManager;
import android.app.IGameManagerService;
import android.app.IGameModeListener;
import android.app.KeyguardManager;
import android.app.TaskStackListener;
import android.app.WindowConfiguration;
import android.content.BroadcastReceiver;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.database.ContentObserver;
import android.os.Handler;
import android.os.PowerManager;
import android.os.Process;
import android.os.RemoteException;
import android.os.ServiceManager;
import android.os.SystemProperties;
import android.os.UserHandle;
import android.os.UserManager;
import android.provider.Settings;
import android.telephony.TelephonyManager;
import android.util.Slog;
import android.view.Display;

import com.android.server.ServiceThread;
import com.android.server.SystemService;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Device-owned scene selection; the vendor daemon retains thermal enforcement. */
public final class IshtarThermalService extends SystemService {
    private static final String TAG = "IshtarThermalProfile";
    private static final String PROFILE_PROPERTY = "sys.ishtar.thermal.profile";
    private static final int MAX_TASKS = 100;
    private static final long UPDATE_DELAY_MS = 100;
    private static final long[] LIFECYCLE_REPLAY_MS = {0, 1000, 3000};

    private final Handler mHandler;
    private final ProfilePublisher mPublisher = new ProfilePublisher();
    private final Runnable mUpdate = () -> reconcile(false);
    // All mutable state below belongs to mHandler.
    private boolean mReceiversRegistered;
    private boolean mSettingsRegistered;
    private boolean mTaskListenerRegistered;
    private boolean mGameListenerRegistered;
    private boolean mLifecycleWatcherReady;
    private long mReplayGeneration;
    private IGameManagerService mGameManager;

    private final TaskStackListener mTaskListener = new TaskStackListener() {
        @Override public void onTaskStackChanged() { requestUpdate(); }
        @Override public void onTaskRemoved(int taskId) { requestUpdate(); }
        @Override public void onTaskMovedToFront(ActivityManager.RunningTaskInfo task) {
            requestUpdate();
        }
        @Override public void onTaskFocusChanged(int taskId, boolean focused) {
            requestUpdate();
        }
        @Override public void onTaskDisplayChanged(int taskId, int displayId) {
            requestUpdate();
        }
    };

    private final IGameModeListener mGameListener = new IGameModeListener.Stub() {
        @Override public void onGameModeChanged(String name, int from, int to, int userId) {
            requestUpdate();
        }
    };

    private final BroadcastReceiver mReceiver = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
            // Intent payloads do not select a profile; always query trusted state again.
            requestUpdate();
        }
    };

    public IshtarThermalService(Context context) {
        super(context);
        ServiceThread thread = new ServiceThread(TAG, Process.THREAD_PRIORITY_BACKGROUND, false);
        thread.start();
        mHandler = new Handler(thread.getLooper());
    }

    @Override public void onStart() {
        mHandler.post(() -> publish(ThermalProfilePolicy.NORMAL, true));
        try {
            System.load("/system_ext/lib64/libishtar_thermal_lifecycle.so");
            Thread watcher = new Thread(() -> {
                try {
                    LifecycleWatcher.watch(() -> mHandler.post(() -> {
                        mLifecycleWatcherReady = true;
                        scheduleLifecycleReplay();
                    }));
                } catch (LinkageError | RuntimeException failure) {
                    Slog.e(TAG, "Lifecycle watcher failed");
                } finally {
                    mHandler.post(() -> {
                        mLifecycleWatcherReady = false;
                        ++mReplayGeneration;
                        publish(ThermalProfilePolicy.NORMAL, true);
                    });
                }
            }, TAG + "-lifecycle");
            watcher.setDaemon(true);
            watcher.start();
        } catch (LinkageError | RuntimeException failure) {
            Slog.e(TAG, "Lifecycle watcher could not start; retaining normal");
        }
    }

    @Override public void onBootPhase(int phase) {
        if (phase >= PHASE_ACTIVITY_MANAGER_READY) {
            mHandler.post(() -> {
                scheduleLifecycleReplay();
                reconcile(true);
            });
        }
    }

    private void requestUpdate() {
        mHandler.removeCallbacks(mUpdate);
        mHandler.postDelayed(mUpdate, UPDATE_DELAY_MS);
    }

    private void scheduleLifecycleReplay() {
        final long generation = ++mReplayGeneration;
        for (long delay : LIFECYCLE_REPLAY_MS) {
            mHandler.postDelayed(() -> {
                if (generation == mReplayGeneration) {
                    // Re-query the current scene; never replay an old game's selected ID.
                    reconcile(true);
                }
            }, delay);
        }
    }

    private void ensureObservers() throws RemoteException {
        Context context = getContext();
        if (!mReceiversRegistered) {
            IntentFilter scenes = new IntentFilter();
            scenes.addAction(Intent.ACTION_SCREEN_ON);
            scenes.addAction(Intent.ACTION_SCREEN_OFF);
            scenes.addAction(Intent.ACTION_USER_PRESENT);
            scenes.addAction(Intent.ACTION_USER_UNLOCKED);
            scenes.addAction(Intent.ACTION_USER_SWITCHED);
            scenes.addAction(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED);
            scenes.addAction(TelephonyManager.ACTION_PHONE_STATE_CHANGED);
            context.registerReceiverAsUser(mReceiver, UserHandle.ALL, scenes, null, mHandler,
                    Context.RECEIVER_EXPORTED);
            IntentFilter packages = new IntentFilter();
            packages.addAction(Intent.ACTION_PACKAGE_ADDED);
            packages.addAction(Intent.ACTION_PACKAGE_REMOVED);
            packages.addAction(Intent.ACTION_PACKAGE_CHANGED);
            packages.addDataScheme("package");
            context.registerReceiverAsUser(mReceiver, UserHandle.ALL, packages, null, mHandler,
                    Context.RECEIVER_EXPORTED);
            mReceiversRegistered = true;
        }
        if (!mSettingsRegistered) {
            ContentObserver observer = new ContentObserver(mHandler) {
                @Override public void onChange(boolean selfChange) { requestUpdate(); }
            };
            for (String key : new String[] {"gamespace_game_list", "gamespace_denied_list",
                    "gamespace_auto_game_detect"}) {
                context.getContentResolver().registerContentObserver(
                        Settings.System.getUriFor(key), false, observer, UserHandle.USER_ALL);
            }
            mSettingsRegistered = true;
        }
        if (!mTaskListenerRegistered) {
            ActivityTaskManager.getService().registerTaskStackListener(mTaskListener);
            mTaskListenerRegistered = true;
        }
        if (!mGameListenerRegistered) {
            mGameManager = IGameManagerService.Stub.asInterface(
                    ServiceManager.getService(Context.GAME_SERVICE));
            if (mGameManager != null) {
                mGameManager.addGameModeListener(mGameListener);
                mGameListenerRegistered = true;
            }
        }
    }

    private void reconcile(boolean force) {
        int selected = ThermalProfilePolicy.NORMAL;
        try {
            ensureObservers();
            Context context = getContext();
            PowerManager power = context.getSystemService(PowerManager.class);
            KeyguardManager keyguard = context.getSystemService(KeyguardManager.class);
            UserManager users = context.getSystemService(UserManager.class);
            TelephonyManager phone = context.getSystemService(TelephonyManager.class);
            int user = ActivityManager.getCurrentUser();
            boolean ready = mTaskListenerRegistered && mGameListenerRegistered
                    && mLifecycleWatcherReady
                    && SystemProperties.getBoolean("sys.boot_completed", false)
                    && "running".equals(SystemProperties.get("init.svc.mi_thermald"))
                    && SystemProperties.getLong("sys.ishtar.thermal.daemon_generation", 0) > 0
                    && power != null && keyguard != null && users != null && phone != null;
            if (ready) {
                boolean unlocked = users.isUserUnlocked(UserHandle.of(user))
                        && !keyguard.isKeyguardLocked();
                selected = ThermalProfilePolicy.select(power.isInteractive(), unlocked,
                        power.isPowerSaveMode(), inCall(phone), true, user, snapshot(user));
            }
        } catch (RemoteException | RuntimeException failure) {
            // Never retain a previous game's request after losing reliable scene state.
            Slog.w(TAG, "Scene state unavailable; requesting normal ("
                    + failure.getClass().getSimpleName() + ")");
        }
        publish(selected, force);
    }

    @SuppressWarnings("deprecation")
    private static boolean inCall(TelephonyManager phone) {
        return phone.getCallState() != TelephonyManager.CALL_STATE_IDLE;
    }

    private List<ThermalProfilePolicy.Task> snapshot(int user) throws RemoteException {
        Context userContext = getContext().createContextAsUser(UserHandle.of(user), 0);
        ContentResolver resolver = userContext.getContentResolver();
        Map<String, Integer> games = ThermalProfilePolicy.parseGames(
                Settings.System.getStringForUser(resolver, "gamespace_game_list", user));
        Set<String> denied = ThermalProfilePolicy.parseDenied(
                Settings.System.getStringForUser(resolver, "gamespace_denied_list", user));
        boolean auto = Settings.System.getIntForUser(resolver,
                "gamespace_auto_game_detect", 1, user) != 0;
        List<ActivityManager.RunningTaskInfo> tasks = ActivityTaskManager.getInstance().getTasks(
                MAX_TASKS, false, false, Display.DEFAULT_DISPLAY);
        if (tasks.size() >= MAX_TASKS) {
            throw new IllegalStateException("Task snapshot may be truncated");
        }
        List<ThermalProfilePolicy.Task> result = new ArrayList<>();
        PackageManager packages = userContext.getPackageManager();
        for (ActivityManager.RunningTaskInfo task : tasks) {
            if (!task.isVisible || task.displayId != Display.DEFAULT_DISPLAY) continue;
            boolean home = task.getActivityType() == WindowConfiguration.ACTIVITY_TYPE_HOME
                    || task.getActivityType() == WindowConfiguration.ACTIVITY_TYPE_RECENTS;
            int mode = 0;
            if (task.userId == user && !home && task.topActivity != null) {
                String name = task.topActivity.getPackageName();
                try {
                    ApplicationInfo info = packages.getApplicationInfo(name,
                            PackageManager.ApplicationInfoFlags.of(0));
                    mode = ThermalProfilePolicy.modeForPackage(name,
                            info.category == ApplicationInfo.CATEGORY_GAME,
                            mGameManager.getGameMode(name, user), games, denied, auto);
                } catch (PackageManager.NameNotFoundException removed) {
                    // Removed or inaccessible visible packages remain non-games.
                }
            }
            result.add(new ThermalProfilePolicy.Task(task.userId, task.displayId,
                    task.isVisible, task.isFocused, home, mode));
        }
        return result;
    }

    private void publish(int profile, boolean force) {
        try {
            if (mPublisher.publish(profile, force, value ->
                    SystemProperties.set(PROFILE_PROPERTY, Integer.toString(value)))) {
                // A property request is not an acknowledgement from mi_thermald.
                Slog.i(TAG, "Requested thermal profile " + profile);
            }
        } catch (RuntimeException failure) {
            Slog.e(TAG, "Thermal request failed (" + failure.getClass().getSimpleName() + ")");
        }
    }
}
