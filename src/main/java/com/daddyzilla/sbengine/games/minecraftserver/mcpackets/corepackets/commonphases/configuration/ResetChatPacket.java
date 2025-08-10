package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.configuration;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

/**
 * Core data-only packet indicating whether chat should be reset.
 */
public class ResetChatPacket implements JavaPacket {

    private boolean reset = true;

    public boolean isReset() {
        return reset;
    }

    public void setReset(boolean reset) {
        this.reset = reset;
    }
}
