package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.world;

import java.util.*;

/**
 * Platform-agnostic chunk representation for shared world generation.
 * Used by both Java and Bedrock adapters to serialize the same chunk data.
 */
public class CommonChunkData {

    private final int chunkX;
    private final int chunkZ;

    private final int[][][] blocks;     // [16][256][16] block IDs
    private final int[] biomeIds;       // [1024] biome data (Java default)
    private final int[] heightmap;      // [256] heightmap (Z * 16 + X)

    private final byte[][][] skyLight;     // [16][256][16] skylight values (0–15)
    private final byte[][][] blockLight;   // [16][256][16] block light values (0–15)

    private final boolean[] sectionPresent;   // [16] flags for section presence
    private boolean isFullChunk = true;       // Default full chunk flag

    private final Map<String, int[]> heightmaps; // Extra heightmap types (e.g., OCEAN_FLOOR)

    public CommonChunkData(int chunkX, int chunkZ) {
        this.chunkX = chunkX;
        this.chunkZ = chunkZ;
        this.blocks = new int[16][256][16];
        this.biomeIds = new int[1024];
        this.heightmap = new int[256];
        this.skyLight = createEmptyLightArray();
        this.blockLight = createEmptyLightArray();
        this.sectionPresent = new boolean[16];
        this.heightmaps = new HashMap<>();
    }

    private byte[][][] createEmptyLightArray() {
        byte[][][] array = new byte[16][256][16];
        for (int x = 0; x < 16; x++) {
            for (int y = 0; y < 256; y++) {
                for (int z = 0; z < 16; z++) {
                    array[x][y][z] = 0;
                }
            }
        }
        return array;
    }

    // === Basic Info ===
    public int getChunkX() {
        return chunkX;
    }

    public int getChunkZ() {
        return chunkZ;
    }

    public boolean isFullChunk() {
        return isFullChunk;
    }

    public void setFullChunk(boolean fullChunk) {
        this.isFullChunk = fullChunk;
    }

    public boolean isSectionPresent(int sectionY) {
        if (sectionY < 0 || sectionY >= 16) return false;
        return sectionPresent[sectionY];
    }

    public void setSectionPresent(int sectionY, boolean present) {
        if (sectionY >= 0 && sectionY < 16) {
            sectionPresent[sectionY] = present;
        }
    }

    // === Blocks ===
    public void setBlock(int x, int y, int z, int blockId) {
        if (x < 0 || x >= 16 || y < 0 || y >= 256 || z < 0 || z >= 16) return;
        blocks[x][y][z] = blockId;
        int heightIndex = z * 16 + x;
        if (blockId != 0 && y > heightmap[heightIndex]) {
            heightmap[heightIndex] = y;
        }
        setSectionPresent(y / 16, true);
    }

    public int getBlock(int x, int y, int z) {
        if (x < 0 || x >= 16 || y < 0 || y >= 256 || z < 0 || z >= 16) return 0;
        return blocks[x][y][z];
    }

    public int[][][] getBlocks() {
        return blocks;
    }

    // === Biomes ===
    public void setBiome(int index, int biomeId) {
        if (index < 0 || index >= 1024) return;
        biomeIds[index] = biomeId;
    }

    public int getBiome(int index) {
        if (index < 0 || index >= 1024) return 0;
        return biomeIds[index];
    }

    public int[] getBiomeIds() {
        return biomeIds;
    }

    // === Heightmap ===
    public int[] getHeightmap() {
        return heightmap;
    }

    public void setHeightmapValue(int x, int z, int height) {
        if (x < 0 || x >= 16 || z < 0 || z >= 16) return;
        heightmap[z * 16 + x] = height;
    }

    public void setHeightmap(String type, int[] values) {
        if (type != null && values != null && values.length == 256) {
            heightmaps.put(type, values);
        }
    }

    public int[] getHeightmap(String type) {
        return heightmaps.getOrDefault(type, new int[256]);
    }

    public Map<String, int[]> getAllHeightmaps() {
        return heightmaps;
    }

    // === Lighting ===
    public void setSkyLight(int x, int y, int z, byte value) {
        if (validCoord(x, y, z)) {
            skyLight[x][y][z] = value;
        }
    }

    public byte getSkyLight(int x, int y, int z) {
        return validCoord(x, y, z) ? skyLight[x][y][z] : 0;
    }

    public void setBlockLight(int x, int y, int z, byte value) {
        if (validCoord(x, y, z)) {
            blockLight[x][y][z] = value;
        }
    }

    public byte getBlockLight(int x, int y, int z) {
        return validCoord(x, y, z) ? blockLight[x][y][z] : 0;
    }

    public byte[][][] getSkyLightData() {
        return skyLight;
    }

    public byte[][][] getBlockLightData() {
        return blockLight;
    }

    private boolean validCoord(int x, int y, int z) {
        return x >= 0 && x < 16 && y >= 0 && y < 256 && z >= 0 && z < 16;
    }
}
