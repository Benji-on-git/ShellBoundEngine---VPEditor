package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.anim;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

/**
 * Core data-only packet representing an animation action (e.g. swing hand).
 * Hand: 0 = main hand, 1 = offhand.
 */
public class AnimationPacket implements JavaPacket {

    private int hand;

    public AnimationPacket() {}

    public AnimationPacket(int hand) {
        this.hand = hand;
    }

    public int getHand() {
        return hand;
    }

    public void setHand(int hand) {
        this.hand = hand;
    }
}
