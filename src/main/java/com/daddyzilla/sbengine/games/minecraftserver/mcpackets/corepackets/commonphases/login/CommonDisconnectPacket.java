package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.login;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

/**
 * Core data-only disconnect reason packet used across protocol phases.
 */
public class CommonDisconnectPacket implements JavaPacket {

    private String reason;
    private boolean hideDisconnectScreen;  // Bedrock only
    private boolean skipMessage;           // Bedrock only

    public CommonDisconnectPacket() {
        this.reason = "";
        this.hideDisconnectScreen = false;
        this.skipMessage = false;
    }

    public CommonDisconnectPacket(String reason) {
        this.reason = reason;
        this.hideDisconnectScreen = false;
        this.skipMessage = false;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public boolean isHideDisconnectScreen() {
        return hideDisconnectScreen;
    }

    public void setHideDisconnectScreen(boolean hideDisconnectScreen) {
        this.hideDisconnectScreen = hideDisconnectScreen;
    }

    public boolean isSkipMessage() {
        return skipMessage;
    }

    public void setSkipMessage(boolean skipMessage) {
        this.skipMessage = skipMessage;
    }
}
