package com.daddyzilla.sbengine.sbcore.services.sbguicomponents;

import java.util.HashSet;
import java.util.Set;

import com.daddyzilla.sbengine.sbcore.services.sbguicomponents.sbguievents.SBGuiClickEvent;
import com.daddyzilla.sbengine.sbcore.services.sbguicomponents.sbguievents.SBGuiDragEvent;
import com.daddyzilla.sbengine.sbcore.services.sbguicomponents.sbguilisteners.SBGuiClickListener;
import com.daddyzilla.sbengine.sbcore.services.sbguicomponents.sbguilisteners.SBGuiDragListener;

public class SBGuiEventDispatcher {

    private static final Set<SBGuiClickListener> clickListeners = new HashSet<>();
    private static final Set<SBGuiDragListener> dragListeners = new HashSet<>();

    public static void registerClickListener(SBGuiClickListener listener) {
        clickListeners.add(listener);
    }

    public static void unregisterClickListener(SBGuiClickListener listener) {
        clickListeners.remove(listener);
    }

    public static void registerDragListener(SBGuiDragListener listener) {
        dragListeners.add(listener);
    }

    public static void unregisterDragListener(SBGuiDragListener listener) {
        dragListeners.remove(listener);
    }

    public static void dispatchClickEvent(SBGuiClickEvent event) {
        for (SBGuiClickListener listener : clickListeners) {
            listener.onGuiClick(event);
        }
    }

    public static void dispatchDragEvent(SBGuiDragEvent event) {
        for (SBGuiDragListener listener : dragListeners) {
            listener.onGuiDrag(event);
        }
    }
}
