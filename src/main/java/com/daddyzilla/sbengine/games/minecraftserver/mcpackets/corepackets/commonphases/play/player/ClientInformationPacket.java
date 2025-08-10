package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.player;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

/**
 * Client → Server packet: tells the server about the client's preferences/settings.
 * Mirrors the Minecraft 1.20+ Client Information packet (0x05).
 */
public class ClientInformationPacket implements JavaPacket {

    private String locale;
    private int viewDistance;
    private int chatMode; // 0: enabled, 1: commands only, 2: hidden
    private boolean chatColors;
    private int displayedSkinParts; // Bitmask
    private int mainHand; // 0: left, 1: right
    private boolean textFilteringEnabled;
    private boolean allowsServerListings;

    public ClientInformationPacket() {}

    public String getLocale() {
        return locale;
    }

    public void setLocale(String locale) {
        this.locale = locale;
    }

    public int getViewDistance() {
        return viewDistance;
    }

    public void setViewDistance(int viewDistance) {
        this.viewDistance = viewDistance;
    }

    public int getChatMode() {
        return chatMode;
    }

    public void setChatMode(int chatMode) {
        this.chatMode = chatMode;
    }

    public boolean isChatColors() {
        return chatColors;
    }

    public void setChatColors(boolean chatColors) {
        this.chatColors = chatColors;
    }

    public int getDisplayedSkinParts() {
        return displayedSkinParts;
    }

    public void setDisplayedSkinParts(int displayedSkinParts) {
        this.displayedSkinParts = displayedSkinParts;
    }

    public int getMainHand() {
        return mainHand;
    }

    public void setMainHand(int mainHand) {
        this.mainHand = mainHand;
    }

    public boolean isTextFilteringEnabled() {
        return textFilteringEnabled;
    }

    public void setTextFilteringEnabled(boolean textFilteringEnabled) {
        this.textFilteringEnabled = textFilteringEnabled;
    }

    public boolean isAllowsServerListings() {
        return allowsServerListings;
    }

    public void setAllowsServerListings(boolean allowsServerListings) {
        this.allowsServerListings = allowsServerListings;
    }
}
