package com.daddyzilla.sbengine.sbcore.services.sbscheduler;

import com.daddyzilla.sbengine.sbcore.services.sbscheduler.sbexecutors_high.AsyncExecutor_H;
import com.daddyzilla.sbengine.sbcore.services.sbscheduler.sbexecutors_high.BackgroundExecutor_H;
import com.daddyzilla.sbengine.sbcore.services.sbscheduler.sbexecutors_high.MainThreadExecutor_H;
import com.daddyzilla.sbengine.sbcore.services.sbscheduler.sbexecutors_high.chat_high.AsyncExecutor_HCH;
import com.daddyzilla.sbengine.sbcore.services.sbscheduler.sbexecutors_high.chat_high.BackgroundExecutor_HCH;
import com.daddyzilla.sbengine.sbcore.services.sbscheduler.sbexecutors_high.chat_high.MainThreadExecutor_HCH;
import com.daddyzilla.sbengine.sbcore.services.sbscheduler.sbexecutors_low.AsyncExecutor_L;
import com.daddyzilla.sbengine.sbcore.services.sbscheduler.sbexecutors_low.BackgroundExecutor_L;
import com.daddyzilla.sbengine.sbcore.services.sbscheduler.sbexecutors_low.MainThreadExecutor_L;
import com.daddyzilla.sbengine.sbcore.services.sbscheduler.sbexecutors_low.chat_low.AsyncExecutor_LCH;
import com.daddyzilla.sbengine.sbcore.services.sbscheduler.sbexecutors_low.chat_low.BackgroundExecutor_LCH;
import com.daddyzilla.sbengine.sbcore.services.sbscheduler.sbexecutors_low.chat_low.MainThreadExecutor_LCH;
import com.daddyzilla.sbengine.sbcore.services.sbscheduler.sbexecutors_medium.AsyncExecutor_M;
import com.daddyzilla.sbengine.sbcore.services.sbscheduler.sbexecutors_medium.BackgroundExecutor_M;
import com.daddyzilla.sbengine.sbcore.services.sbscheduler.sbexecutors_medium.MainThreadExecutor_M;
import com.daddyzilla.sbengine.sbcore.services.sbscheduler.sbexecutors_medium.chat_medium.AsyncExecutor_MCH;
import com.daddyzilla.sbengine.sbcore.services.sbscheduler.sbexecutors_medium.chat_medium.BackgroundExecutor_MCH;
import com.daddyzilla.sbengine.sbcore.services.sbscheduler.sbexecutors_medium.chat_medium.MainThreadExecutor_MCH;

public class SBScheduleManager {

    private static SBScheduleManager instance;

    private SBExecutorFactory.SpecTier tier;
    private boolean chatEnabled;

    private MainThreadExecutor_H mainThreadExecutor_H;
    private AsyncExecutor_H asyncExecutor_H;
    private BackgroundExecutor_H backgroundExecutor_H;

    private MainThreadExecutor_M mainThreadExecutor_M;
    private AsyncExecutor_M asyncExecutor_M;
    private BackgroundExecutor_M backgroundExecutor_M;

    private MainThreadExecutor_L mainThreadExecutor_L;
    private AsyncExecutor_L asyncExecutor_L;
    private BackgroundExecutor_L backgroundExecutor_L;

    private MainThreadExecutor_HCH mainThreadExecutor_HCH;
    private AsyncExecutor_HCH asyncExecutor_HCH;
    private BackgroundExecutor_HCH backgroundExecutor_HCH;

    private MainThreadExecutor_MCH mainThreadExecutor_MCH;
    private AsyncExecutor_MCH asyncExecutor_MCH;
    private BackgroundExecutor_MCH backgroundExecutor_MCH;

    private MainThreadExecutor_LCH mainThreadExecutor_LCH;
    private AsyncExecutor_LCH asyncExecutor_LCH;
    private BackgroundExecutor_LCH backgroundExecutor_LCH;

    private SBScheduleManager(SBExecutorFactory.SpecTier tier, boolean chatEnabled) {
        this.tier = tier;
        this.chatEnabled = chatEnabled;

        switch (tier) {
            case HIGH:
                mainThreadExecutor_H = new MainThreadExecutor_H();
                asyncExecutor_H = new AsyncExecutor_H();
                backgroundExecutor_H = new BackgroundExecutor_H();

                if (chatEnabled) {
                    mainThreadExecutor_HCH = new MainThreadExecutor_HCH();
                    asyncExecutor_HCH = new AsyncExecutor_HCH();
                    backgroundExecutor_HCH = new BackgroundExecutor_HCH();
                }
                break;
            case MEDIUM:
                mainThreadExecutor_M = new MainThreadExecutor_M();
                asyncExecutor_M = new AsyncExecutor_M();
                backgroundExecutor_M = new BackgroundExecutor_M();

                if (chatEnabled) {
                    mainThreadExecutor_MCH = new MainThreadExecutor_MCH();
                    asyncExecutor_MCH = new AsyncExecutor_MCH();
                    backgroundExecutor_MCH = new BackgroundExecutor_MCH();
                }
                break;
            case LOW:
                mainThreadExecutor_L = new MainThreadExecutor_L();
                asyncExecutor_L = new AsyncExecutor_L();
                backgroundExecutor_L = new BackgroundExecutor_L();

                if (chatEnabled) {
                    mainThreadExecutor_LCH = new MainThreadExecutor_LCH();
                    asyncExecutor_LCH = new AsyncExecutor_LCH();
                    backgroundExecutor_LCH = new BackgroundExecutor_LCH();
                }
                break;
            default:
                throw new IllegalArgumentException("Unknown SpecTier: " + tier);
        }
    }

    public static void init(SBExecutorFactory.SpecTier tier, boolean chatEnabled) {
        if (instance == null) {
            instance = new SBScheduleManager(tier, chatEnabled);
        }
    }

    public static SBScheduleManager getInstance() {
        if (instance == null) throw new IllegalStateException("SBScheduleManager not initialized");
        return instance;
    }

    public void runOnMainThread(SBTask task) {
        if (chatEnabled) {
            switch (tier) {
                case HIGH -> mainThreadExecutor_HCH.executeSBTask(task);
                case MEDIUM -> mainThreadExecutor_MCH.executeSBTask(task);
                case LOW -> mainThreadExecutor_LCH.executeSBTask(task);
            }
        } else {
            switch (tier) {
                case HIGH -> mainThreadExecutor_H.executeSBTask(task);
                case MEDIUM -> mainThreadExecutor_M.executeSBTask(task);
                case LOW -> mainThreadExecutor_L.executeSBTask(task);
            }
        }
    }

    public void runAsync(SBTask task) {
        if (chatEnabled) {
            switch (tier) {
                case HIGH -> asyncExecutor_HCH.runAsync(task);
                case MEDIUM -> asyncExecutor_MCH.runAsync(task);
                case LOW -> asyncExecutor_LCH.runAsync(task);
            }
        } else {
            switch (tier) {
                case HIGH -> asyncExecutor_H.runAsync(task);
                case MEDIUM -> asyncExecutor_M.runAsync(task);
                case LOW -> asyncExecutor_L.runAsync(task);
            }
        }
    }

    public void runAsyncDelayed(SBTask task, long delayMillis) {
        if (chatEnabled) {
            switch (tier) {
                case HIGH -> asyncExecutor_HCH.runAsyncDelayed(task, delayMillis);
                case MEDIUM -> asyncExecutor_MCH.runAsyncDelayed(task, delayMillis);
                case LOW -> asyncExecutor_LCH.runAsyncDelayed(task, delayMillis);
            }
        } else {
            switch (tier) {
                case HIGH -> asyncExecutor_H.runAsyncDelayed(task, delayMillis);
                case MEDIUM -> asyncExecutor_M.runAsyncDelayed(task, delayMillis);
                case LOW -> asyncExecutor_L.runAsyncDelayed(task, delayMillis);
            }
        }
    }

    public void runAsyncRepeating(SBTask task, long initialDelayMillis, long periodMillis) {
        if (chatEnabled) {
            switch (tier) {
                case HIGH -> asyncExecutor_HCH.runAsyncRepeating(task, initialDelayMillis, periodMillis);
                case MEDIUM -> asyncExecutor_MCH.runAsyncRepeating(task, initialDelayMillis, periodMillis);
                case LOW -> asyncExecutor_LCH.runAsyncRepeating(task, initialDelayMillis, periodMillis);
            }
        } else {
            switch (tier) {
                case HIGH -> asyncExecutor_H.runAsyncRepeating(task, initialDelayMillis, periodMillis);
                case MEDIUM -> asyncExecutor_M.runAsyncRepeating(task, initialDelayMillis, periodMillis);
                case LOW -> asyncExecutor_L.runAsyncRepeating(task, initialDelayMillis, periodMillis);
            }
        }
    }

    public void runBackground(SBTask task) {
        if (chatEnabled) {
            switch (tier) {
                case HIGH -> backgroundExecutor_HCH.runBackground(task);
                case MEDIUM -> backgroundExecutor_MCH.runBackground(task);
                case LOW -> backgroundExecutor_LCH.runBackground(task);
            }
        } else {
            switch (tier) {
                case HIGH -> backgroundExecutor_H.runBackground(task);
                case MEDIUM -> backgroundExecutor_M.runBackground(task);
                case LOW -> backgroundExecutor_L.runBackground(task);
            }
        }
    }

    public void runBackgroundDelayed(SBTask task, long delayMillis) {
        if (chatEnabled) {
            switch (tier) {
                case HIGH -> backgroundExecutor_HCH.runBackgroundDelayed(task, delayMillis);
                case MEDIUM -> backgroundExecutor_MCH.runBackgroundDelayed(task, delayMillis);
                case LOW -> backgroundExecutor_LCH.runBackgroundDelayed(task, delayMillis);
            }
        } else {
            switch (tier) {
                case HIGH -> backgroundExecutor_H.runBackgroundDelayed(task, delayMillis);
                case MEDIUM -> backgroundExecutor_M.runBackgroundDelayed(task, delayMillis);
                case LOW -> backgroundExecutor_L.runBackgroundDelayed(task, delayMillis);
            }
        }
    }

    public void shutdown() {
        if (chatEnabled) {
            switch (tier) {
                case HIGH -> {
                    mainThreadExecutor_HCH.executePendingTasks();
                    asyncExecutor_HCH.shutdown();
                    backgroundExecutor_HCH.shutdown();
                }
                case MEDIUM -> {
                    mainThreadExecutor_MCH.executePendingTasks();
                    asyncExecutor_MCH.shutdown();
                    backgroundExecutor_MCH.shutdown();
                }
                case LOW -> {
                    mainThreadExecutor_LCH.executePendingTasks();
                    asyncExecutor_LCH.shutdown();
                    backgroundExecutor_LCH.shutdown();
                }
            }
        } else {
            switch (tier) {
                case HIGH -> {
                    mainThreadExecutor_H.executePendingTasks();
                    asyncExecutor_H.shutdown();
                    backgroundExecutor_H.shutdown();
                }
                case MEDIUM -> {
                    mainThreadExecutor_M.executePendingTasks();
                    asyncExecutor_M.shutdown();
                    backgroundExecutor_M.shutdown();
                }
                case LOW -> {
                    mainThreadExecutor_L.executePendingTasks();
                    asyncExecutor_L.shutdown();
                    backgroundExecutor_L.shutdown();
                }
            }
        }
    }
}
