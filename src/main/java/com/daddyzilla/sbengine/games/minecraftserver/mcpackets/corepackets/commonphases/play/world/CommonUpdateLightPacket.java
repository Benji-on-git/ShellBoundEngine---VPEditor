package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.world;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

public class CommonUpdateLightPacket implements JavaPacket {

    private int chunkX;
    private int chunkZ;
    private boolean trustEdges;
    private long skyLightMask;
    private long blockLightMask;
    private long emptySkyLightMask;
    private long emptyBlockLightMask;
    private byte[][] skyLightArrays;
    private byte[][] blockLightArrays;

    public CommonUpdateLightPacket() {}

    public int getChunkX() {
        return chunkX;
    }

    public void setChunkX(int chunkX) {
        this.chunkX = chunkX;
    }

    public int getChunkZ() {
        return chunkZ;
    }

    public void setChunkZ(int chunkZ) {
        this.chunkZ = chunkZ;
    }

    public boolean isTrustEdges() {
        return trustEdges;
    }

    public void setTrustEdges(boolean trustEdges) {
        this.trustEdges = trustEdges;
    }

    public long getSkyLightMask() {
        return skyLightMask;
    }

    public void setSkyLightMask(long skyLightMask) {
        this.skyLightMask = skyLightMask;
    }

    public long getBlockLightMask() {
        return blockLightMask;
    }

    public void setBlockLightMask(long blockLightMask) {
        this.blockLightMask = blockLightMask;
    }

    public long getEmptySkyLightMask() {
        return emptySkyLightMask;
    }

    public void setEmptySkyLightMask(long emptySkyLightMask) {
        this.emptySkyLightMask = emptySkyLightMask;
    }

    public long getEmptyBlockLightMask() {
        return emptyBlockLightMask;
    }

    public void setEmptyBlockLightMask(long emptyBlockLightMask) {
        this.emptyBlockLightMask = emptyBlockLightMask;
    }

    public byte[][] getSkyLightArrays() {
        return skyLightArrays;
    }

    public void setSkyLightArrays(byte[][] skyLightArrays) {
        this.skyLightArrays = skyLightArrays;
    }

    public byte[][] getBlockLightArrays() {
        return blockLightArrays;
    }

    public void setBlockLightArrays(byte[][] blockLightArrays) {
        this.blockLightArrays = blockLightArrays;
    }
}
