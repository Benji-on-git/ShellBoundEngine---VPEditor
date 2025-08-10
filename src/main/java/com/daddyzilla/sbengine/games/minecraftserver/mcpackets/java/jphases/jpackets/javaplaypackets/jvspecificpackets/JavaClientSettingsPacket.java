package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javaplaypackets.jvspecificpackets;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

public class JavaClientSettingsPacket implements JavaPacket {
    private final String locale;
    private final byte viewDistance;
    private final int chatMode;
    private final boolean chatColors;
    private final byte displayedSkinParts;
    private final int mainHand;

    public JavaClientSettingsPacket(String locale, byte viewDistance, int chatMode, boolean chatColors, byte displayedSkinParts, int mainHand) {
        this.locale = locale;
        this.viewDistance = viewDistance;
        this.chatMode = chatMode;
        this.chatColors = chatColors;
        this.displayedSkinParts = displayedSkinParts;
        this.mainHand = mainHand;
    }

    public String getLocale() {
        return locale;
    }

    public byte getViewDistance() {
        return viewDistance;
    }

    public int getChatMode() {
        return chatMode;
    }

    public boolean isChatColors() {
        return chatColors;
    }

    public byte getDisplayedSkinParts() {
        return displayedSkinParts;
    }

    public int getMainHand() {
        return mainHand;
    }
}
