package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.world;

public class CommonFlatChunkManager implements CommonChunkManager {

    @Override
    public CommonChunkData getChunk(int chunkX, int chunkZ) {
        CommonChunkData chunk = new CommonChunkData(chunkX, chunkZ);

        // Build a simple flat terrain:
        // y=60: bedrock
        // y=61–63: dirt
        // y=64: grass
        // y>64: air (default)

        for (int y = 0; y < 256; y++) {
            int blockId;

            if (y == 60) {
                blockId = 7; // Bedrock
            } else if (y >= 61 && y <= 63) {
                blockId = 3; // Dirt
            } else if (y == 64) {
                blockId = 2; // Grass block
            } else {
                blockId = 0; // Air
            }

            for (int x = 0; x < 16; x++) {
                for (int z = 0; z < 16; z++) {
                    chunk.setBlock(x, y, z, blockId);
                }
            }
        }

        return chunk;
    }
}
