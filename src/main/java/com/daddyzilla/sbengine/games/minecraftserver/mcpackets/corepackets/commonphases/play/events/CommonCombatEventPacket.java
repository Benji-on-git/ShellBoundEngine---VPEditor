package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.events;

import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

public class CommonCombatEventPacket implements JavaPacket {

    public static final int ENTER_COMBAT = 0;
    public static final int END_COMBAT = 1;
    public static final int ENTITY_DEAD = 2;

    private int eventType;
    private int duration; // Used for END_COMBAT event (duration in ticks)
    private UUID entityId; // Entity involved (killer or dead entity)

    public CommonCombatEventPacket() {}

    public int getEventType() {
        return eventType;
    }

    public void setEventType(int eventType) {
        this.eventType = eventType;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public UUID getEntityId() {
        return entityId;
    }

    public void setEntityId(UUID entityId) {
        this.entityId = entityId;
    }
}
