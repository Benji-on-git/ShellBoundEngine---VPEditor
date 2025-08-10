package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.player;

import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

/**
 * Data-only packet representing player info (used in player list).
 */
public class PlayerInfoPacket implements JavaPacket {

    private UUID uuid;
    private String username;

    public PlayerInfoPacket() {}

    public PlayerInfoPacket(UUID uuid, String username) {
        this.uuid = uuid;
        this.username = username;
    }

    public UUID getUuid() {
        return uuid;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
