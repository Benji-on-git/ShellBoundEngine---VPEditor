package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.specificphases.brspecific;

/**
 * Bedrock-specific core packet representing a simple text message.
 * Data-only — all read/write logic handled in BRTextAdpt.
 */
public class BRTextPacket {

    private String message;

    public BRTextPacket() {}

    public BRTextPacket(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
