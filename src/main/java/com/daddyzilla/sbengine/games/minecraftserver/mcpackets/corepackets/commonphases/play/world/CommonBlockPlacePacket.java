package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.world;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

/**
 * Data-only packet for block placement (Client → Server).
 */
public class CommonBlockPlacePacket implements JavaPacket {

    private int hand; // 0 = main hand, 1 = offhand
    private long location; // block position as long
    private int face; // 0-5 direction
    private float cursorX;
    private float cursorY;
    private float cursorZ;
    private boolean insideBlock;

    public CommonBlockPlacePacket() {}

    // Getters and Setters

    public int getHand() { return hand; }
    public void setHand(int hand) { this.hand = hand; }

    public long getLocation() { return location; }
    public void setLocation(long location) { this.location = location; }

    public int getFace() { return face; }
    public void setFace(int face) { this.face = face; }

    public float getCursorX() { return cursorX; }
    public void setCursorX(float cursorX) { this.cursorX = cursorX; }

    public float getCursorY() { return cursorY; }
    public void setCursorY(float cursorY) { this.cursorY = cursorY; }

    public float getCursorZ() { return cursorZ; }
    public void setCursorZ(float cursorZ) { this.cursorZ = cursorZ; }

    public boolean isInsideBlock() { return insideBlock; }
    public void setInsideBlock(boolean insideBlock) { this.insideBlock = insideBlock; }
}
