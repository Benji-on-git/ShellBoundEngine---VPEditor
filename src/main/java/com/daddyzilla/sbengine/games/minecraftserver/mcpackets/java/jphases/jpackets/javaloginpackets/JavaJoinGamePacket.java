package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javaloginpackets;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

/**
 * Core representation of Join Game packet (Server → Client).
 * Triggers transition to PLAY state.
 */
public class JavaJoinGamePacket implements JavaPacket {

    private int entityId;
    private byte gamemode = 0;
    private byte previousGamemode = -1;
    private String worldName = "minecraft:overworld";

    public JavaJoinGamePacket() {
        this(1);
    }

    public JavaJoinGamePacket(int entityId) {
        this.entityId = entityId;
    }

    public int getEntityId() {
        return entityId;
    }

    public void setEntityId(int entityId) {
        this.entityId = entityId;
    }

    public byte getGamemode() {
        return gamemode;
    }

    public void setGamemode(byte gamemode) {
        this.gamemode = gamemode;
    }

    public byte getPreviousGamemode() {
        return previousGamemode;
    }

    public void setPreviousGamemode(byte previousGamemode) {
        this.previousGamemode = previousGamemode;
    }

    public String getWorldName() {
        return worldName;
    }

    public void setWorldName(String worldName) {
        this.worldName = worldName;
    }
}
