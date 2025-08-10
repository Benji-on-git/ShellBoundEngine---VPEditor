package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javaplaypackets.javaplayerpackets;

import java.util.List;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

public class JavaPlayerInfoPacket implements JavaPacket {

    public enum Action {
        ADD_PLAYER,
        UPDATE_GAMEMODE,
        UPDATE_LATENCY,
        UPDATE_DISPLAY_NAME,
        REMOVE_PLAYER
    }

    public static class PlayerInfoData {
        private final UUID uuid;
        private final String name;
        private final int latency;
        private final int gameMode;
        private final String displayName;

        public PlayerInfoData(UUID uuid, String name, int latency, int gameMode, String displayName) {
            this.uuid = uuid;
            this.name = name;
            this.latency = latency;
            this.gameMode = gameMode;
            this.displayName = displayName;
        }

        public UUID getUuid() {
            return uuid;
        }

        public String getName() {
            return name;
        }

        public int getLatency() {
            return latency;
        }

        public int getGameMode() {
            return gameMode;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    private JavaPlayerInfoPacket.Action action;
    private List<PlayerInfoData> entries;

    public JavaPlayerInfoPacket() {}

    public JavaPlayerInfoPacket(Action action, List<PlayerInfoData> entries) {
        this.action = action;
        this.entries = entries;
    }

    public Action getAction() {
        return action;
    }

    public void setAction(Action action) {
        this.action = action;
    }

    public List<PlayerInfoData> getEntries() {
        return entries;
    }

    public void setEntries(List<PlayerInfoData> entries) {
        this.entries = entries;
    }
}
