package com.daddyzilla.sbengine.sbcore.services.sbguicomponents.sbguievents;

import java.util.UUID;

public class SBGuiClickEvent {

    private final UUID playerId;
    private final int slot;
    private final ClickType clickType;

    public enum ClickType {
        LEFT_CLICK,
        RIGHT_CLICK,
        SHIFT_LEFT_CLICK,
        SHIFT_RIGHT_CLICK
    }

    public SBGuiClickEvent(UUID playerId, int slot, ClickType clickType) {
        this.playerId = playerId;
        this.slot = slot;
        this.clickType = clickType;
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public int getSlot() {
        return slot;
    }

    public ClickType getClickType() {
        return clickType;
    }
}
