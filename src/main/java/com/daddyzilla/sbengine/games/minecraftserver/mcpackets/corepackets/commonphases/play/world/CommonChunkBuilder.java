package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.world;

/**
 * Utility class to generate platform-agnostic chunk data for both Java and Bedrock.
 * This can be swapped later with real terrain generation logic.
 */
public class CommonChunkBuilder {

    /**
     * Generates a simple chunk with a flat layer of grass at Y=64.
     * @param chunkX Chunk X coordinate
     * @param chunkZ Chunk Z coordinate
     * @return CommonChunkData representing the chunk
     */
    public static CommonChunkData generateFlatChunk(int chunkX, int chunkZ) {
        CommonChunkData chunk = new CommonChunkData(chunkX, chunkZ);

        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                // Bedrock base layer
                chunk.setBlock(x, 0, z, 7); // Bedrock (block ID 7)
                // Stone sublayers
                for (int y = 1; y < 63; y++) {
                    chunk.setBlock(x, y, z, 1); // Stone (block ID 1)
                }
                // Surface layer
                chunk.setBlock(x, 63, z, 3); // Dirt (block ID 3)
                chunk.setBlock(x, 64, z, 2); // Grass block (block ID 2)
            }
        }

        // Fill biome data with plains (biome ID 1)
        for (int i = 0; i < 1024; i++) {
            chunk.setBiome(i, 1);
        }

        return chunk;
    }
}
