package com.daddyzilla.sbengine.sbcore.sbguicomponents;

import com.daddyzilla.sbengine.sbcore.sbguicomponents.sbguievents.SBGuiClickEvent;
import com.daddyzilla.sbengine.sbcore.sbguicomponents.sbguievents.SBGuiDragEvent;
import com.daddyzilla.sbengine.sbcore.sbguicomponents.sbguilisteners.SBGuiClickListener;
import com.daddyzilla.sbengine.sbcore.sbguicomponents.sbguilisteners.SBGuiDragListener;

import java.util.HashSet;
import java.util.Set;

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
