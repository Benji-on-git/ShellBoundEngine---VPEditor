package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.entity;

import java.util.ArrayList;
import java.util.List;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

public class CommonEntityEquipmentPacket implements JavaPacket {

    private int entityId;
    private List<EquipmentSlot> equipmentSlots = new ArrayList<>();

    public CommonEntityEquipmentPacket() {}

    public int getEntityId() {
        return entityId;
    }

    public void setEntityId(int entityId) {
        this.entityId = entityId;
    }

    public List<EquipmentSlot> getEquipmentSlots() {
        return equipmentSlots;
    }

    public void setEquipmentSlots(List<EquipmentSlot> equipmentSlots) {
        this.equipmentSlots = equipmentSlots;
    }

    public void addEquipmentSlot(EquipmentSlot slot) {
        this.equipmentSlots.add(slot);
    }

    public static class EquipmentSlot {
        private int slot;
        private Object item; // Replace Object with your ItemStack class if available

        public EquipmentSlot(int slot, Object item) {
            this.slot = slot;
            this.item = item;
        }

        public int getSlot() {
            return slot;
        }

        public void setSlot(int slot) {
            this.slot = slot;
        }

        public Object getItem() {
            return item;
        }

        public void setItem(Object item) {
            this.item = item;
        }
    }
}
