package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javaplaypackets.jvspecificpackets;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

/**
 * Represents the player's arm swing action (e.g. left or right hand).
 * Packet ID: 0x10 (serverbound)
 */
public class JavaSwingArmPacket implements JavaPacket {

    private int hand; // 0 = main hand, 1 = off-hand

    public JavaSwingArmPacket() {}

    public JavaSwingArmPacket(int hand) {
        this.hand = hand;
    }

    public int getHand() {
        return hand;
    }

    public void setHand(int hand) {
        this.hand = hand;
    }
}
