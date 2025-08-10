package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javaplaypackets.javaplayerpackets;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

/**
 * Data-only packet class for Player Respawn (ID 0x3D or 0x40 depending on version).
 */
public class JavaPlayerRespawnPacket implements JavaPacket {

    private int dimension;
    private long hashedSeed;
    private byte gamemode;
    private byte previousGamemode;
    private boolean isDebug;
    private boolean isFlat;
    private boolean copyMetadata;

    public JavaPlayerRespawnPacket() {}

    public JavaPlayerRespawnPacket(int dimension, long hashedSeed, byte gamemode, byte previousGamemode,
                                    boolean isDebug, boolean isFlat, boolean copyMetadata) {
        this.dimension = dimension;
        this.hashedSeed = hashedSeed;
        this.gamemode = gamemode;
        this.previousGamemode = previousGamemode;
        this.isDebug = isDebug;
        this.isFlat = isFlat;
        this.copyMetadata = copyMetadata;
    }

    public int getDimension() {
        return dimension;
    }

    public void setDimension(int dimension) {
        this.dimension = dimension;
    }

    public long getHashedSeed() {
        return hashedSeed;
    }

    public void setHashedSeed(long hashedSeed) {
        this.hashedSeed = hashedSeed;
    }

    public byte getGamemode() {
        return gamemode;
    }

    public void setGamemode(byte gamemode) {
        this.gamemode = gamemode;
    }

    public byte getPreviousGamemode() {
        return previousGamemode;
    }

    public void setPreviousGamemode(byte previousGamemode) {
        this.previousGamemode = previousGamemode;
    }

    public boolean isDebug() {
        return isDebug;
    }

    public void setDebug(boolean debug) {
        isDebug = debug;
    }

    public boolean isFlat() {
        return isFlat;
    }

    public void setFlat(boolean flat) {
        isFlat = flat;
    }

    public boolean isCopyMetadata() {
        return copyMetadata;
    }

    public void setCopyMetadata(boolean copyMetadata) {
        this.copyMetadata = copyMetadata;
    }
}