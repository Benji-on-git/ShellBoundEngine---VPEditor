package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.inventory;

import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

public class CommonBossBarPacket implements JavaPacket {

    private UUID bossBarId;
    private int action;
    private String title;
    private float health;
    private int color;
    private int overlay;
    private byte flags;

    public CommonBossBarPacket() {}

    public UUID getBossBarId() {
        return bossBarId;
    }

    public void setBossBarId(UUID bossBarId) {
        this.bossBarId = bossBarId;
    }

    public int getAction() {
        return action;
    }

    public void setAction(int action) {
        this.action = action;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public float getHealth() {
        return health;
    }

    public void setHealth(float health) {
        this.health = health;
    }

    public int getColor() {
        return color;
    }

    public void setColor(int color) {
        this.color = color;
    }

    public int getOverlay() {
        return overlay;
    }

    public void setOverlay(int overlay) {
        this.overlay = overlay;
    }

    public byte getFlags() {
        return flags;
    }

    public void setFlags(byte flags) {
        this.flags = flags;
    }
}
