package com.daddyzilla.sbengine.sbcore.services.sbscheduler;

import com.daddyzilla.sbengine.sbcore.services.sbscheduler.sbexecutors_common.AsyncExecutor;
import com.daddyzilla.sbengine.sbcore.services.sbscheduler.sbexecutors_common.BackgroundExecutor;
import com.daddyzilla.sbengine.sbcore.services.sbscheduler.sbexecutors_common.MainThreadExecutor;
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

public class SBExecutorFactory {

    public enum SpecTier {
        LOW,
        MEDIUM,
        HIGH
    }

    private final boolean chatEnabled;

    private final MainThreadExecutor mainThreadExecutor;
    private final AsyncExecutor asyncExecutor;
    private final BackgroundExecutor backgroundExecutor;

    private final MainThreadExecutor chatMainThreadExecutor;
    private final AsyncExecutor chatAsyncExecutor;
    private final BackgroundExecutor chatBackgroundExecutor;

    private SBExecutorFactory(SpecTier tier, boolean chatEnabled) {
        this.chatEnabled = chatEnabled;

        switch (tier) {
            case LOW:
                mainThreadExecutor = new MainThreadExecutor_L();
                asyncExecutor = new AsyncExecutor_L();
                backgroundExecutor = new BackgroundExecutor_L();

                if (chatEnabled) {
                    chatMainThreadExecutor = new MainThreadExecutor_LCH();
                    chatAsyncExecutor = new AsyncExecutor_LCH();
                    chatBackgroundExecutor = new BackgroundExecutor_LCH();
                } else {
                    chatMainThreadExecutor = null;
                    chatAsyncExecutor = null;
                    chatBackgroundExecutor = null;
                }
                break;

            case MEDIUM:
                mainThreadExecutor = new MainThreadExecutor_M();
                asyncExecutor = new AsyncExecutor_M();
                backgroundExecutor = new BackgroundExecutor_M();

                if (chatEnabled) {
                    chatMainThreadExecutor = new MainThreadExecutor_MCH();
                    chatAsyncExecutor = new AsyncExecutor_MCH();
                    chatBackgroundExecutor = new BackgroundExecutor_MCH();
                } else {
                    chatMainThreadExecutor = null;
                    chatAsyncExecutor = null;
                    chatBackgroundExecutor = null;
                }
                break;

            case HIGH:
                mainThreadExecutor = new MainThreadExecutor_H();
                asyncExecutor = new AsyncExecutor_H();
                backgroundExecutor = new BackgroundExecutor_H();

                if (chatEnabled) {
                    chatMainThreadExecutor = new MainThreadExecutor_HCH();
                    chatAsyncExecutor = new AsyncExecutor_HCH();
                    chatBackgroundExecutor = new BackgroundExecutor_HCH();
                } else {
                    chatMainThreadExecutor = null;
                    chatAsyncExecutor = null;
                    chatBackgroundExecutor = null;
                }
                break;

            default:
                throw new IllegalArgumentException("Unknown SpecTier: " + tier);
        }
    }

    public static SBExecutorFactory create(SpecTier tier, boolean chatEnabled) {
        return new SBExecutorFactory(tier, chatEnabled);
    }

    public MainThreadExecutor getMainThreadExecutor() {
        return chatEnabled && chatMainThreadExecutor != null ? chatMainThreadExecutor : mainThreadExecutor;
    }

    public AsyncExecutor getAsyncExecutor() {
        return chatEnabled && chatAsyncExecutor != null ? chatAsyncExecutor : asyncExecutor;
    }

    public BackgroundExecutor getBackgroundExecutor() {
        return chatEnabled && chatBackgroundExecutor != null ? chatBackgroundExecutor : backgroundExecutor;
    }

    // Optional getters for direct chat executor access:
    public MainThreadExecutor getChatMainThreadExecutor() {
        return chatMainThreadExecutor;
    }

    public AsyncExecutor getChatAsyncExecutor() {
        return chatAsyncExecutor;
    }

    public BackgroundExecutor getChatBackgroundExecutor() {
        return chatBackgroundExecutor;
    }
}
