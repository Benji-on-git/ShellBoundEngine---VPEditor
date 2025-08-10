package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.action;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

/**
 * Core data-only packet representing player ability flags (e.g. flight, invulnerability).
 */
public class PlayerAbilitiesPacket implements JavaPacket {

    private byte flags;

    public PlayerAbilitiesPacket() {}

    public PlayerAbilitiesPacket(byte flags) {
        this.flags = flags;
    }

    public byte getFlags() {
        return flags;
    }

    public void setFlags(byte flags) {
        this.flags = flags;
    }
}
