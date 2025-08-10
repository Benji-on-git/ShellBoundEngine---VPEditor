package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.world;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

public class CommonUnloadChunkPacket implements JavaPacket {
    private int chunkX;
    private int chunkZ;

    public CommonUnloadChunkPacket() {}

    public CommonUnloadChunkPacket(int chunkX, int chunkZ) {
        this.chunkX = chunkX;
        this.chunkZ = chunkZ;
    }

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
}
