package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.world;

/**
 * CommonChunkManager provides platform-agnostic chunk data to both Java and Bedrock systems.
 */
public interface CommonChunkManager {

    /**
     * Returns a shared CommonChunkData object at the given coordinates.
     *
     * @param chunkX the chunk X-coordinate
     * @param chunkZ the chunk Z-coordinate
     * @return the CommonChunkData to be adapted by Java or Bedrock
     */
    CommonChunkData getChunk(int chunkX, int chunkZ);

    /**
     * Optional generation method — can be overridden for procedural generation or testing.
     * Provides a default implementation using CommonChunkBuilder.
     *
     * @param chunkX the chunk X-coordinate
     * @param chunkZ the chunk Z-coordinate
     * @return a flat generated CommonChunkData
     */
    default CommonChunkData generateChunk(int chunkX, int chunkZ) {
        return CommonChunkBuilder.generateFlatChunk(chunkX, chunkZ);
    }
}
