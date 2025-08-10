package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.action;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

/**
 * Core data-only packet representing item use (e.g. right-click with hand).
 * Hand values: 0 = main hand, 1 = offhand.
 */
public class UseItemPacket implements JavaPacket {

    private int hand;

    public UseItemPacket() {}

    public UseItemPacket(int hand) {
        this.hand = hand;
    }

    public int getHand() {
        return hand;
    }

    public void setHand(int hand) {
        this.hand = hand;
    }
}
