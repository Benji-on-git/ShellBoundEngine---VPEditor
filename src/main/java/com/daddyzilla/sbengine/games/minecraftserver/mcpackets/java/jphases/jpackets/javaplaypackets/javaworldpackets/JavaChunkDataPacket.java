package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javaplaypackets.javaworldpackets;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.world.CommonChunkData;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

public class JavaChunkDataPacket implements JavaPacket {

    private int chunkX;
    private int chunkZ;
    private boolean fullChunk = true;

    private int[][][] blockIds; // [16][256][16] block IDs
    private int[] biomeIds;     // [1024]
    private int[] heightmap;    // [256]

    public JavaChunkDataPacket() {
        this.blockIds = new int[16][256][16];
        this.biomeIds = new int[1024];
        this.heightmap = new int[256];
    }

    public JavaChunkDataPacket(int chunkX, int chunkZ) {
        this();
        this.chunkX = chunkX;
        this.chunkZ = chunkZ;
    }

    // === Setters/Getters ===

    public int getChunkX() { return chunkX; }
    public int getChunkZ() { return chunkZ; }

    public boolean isFullChunk() { return fullChunk; }
    public void setFullChunk(boolean fullChunk) { this.fullChunk = fullChunk; }

    public void setChunkX(int chunkX) { this.chunkX = chunkX; }
    public void setChunkZ(int chunkZ) { this.chunkZ = chunkZ; }

    public int[][][] getBlockIds() { return blockIds; }
    public int[] getBiomeIds() { return biomeIds; }
    public int[] getHeightmap() { return heightmap; }

    public void setChunkData(CommonChunkData chunk) {
        this.blockIds = chunk.getBlocks();
        this.biomeIds = chunk.getBiomeIds();
        this.heightmap = chunk.getHeightmap();
    }

    public void setBlock(int x, int y, int z, int blockId) {
        if (x < 0 || x >= 16 || y < 0 || y >= 256 || z < 0 || z >= 16) return;
        blockIds[x][y][z] = blockId;
    }
}
