package com.daddyzilla.sbengine.sbcore.services.sbguicomponents.sbguievents;

import java.util.Map;
import java.util.UUID;

public class SBGuiDragEvent {

    private final UUID playerId;
    private final Map<Integer, Integer> slotToAmountMap; // slot → amount dragged

    public SBGuiDragEvent(UUID playerId, Map<Integer, Integer> slotToAmountMap) {
        this.playerId = playerId;
        this.slotToAmountMap = slotToAmountMap;
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public Map<Integer, Integer> getSlotToAmountMap() {
        return slotToAmountMap;
    }
}
