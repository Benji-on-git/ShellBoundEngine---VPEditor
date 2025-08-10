package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.specificphases.brspecific;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.world.CommonChunkData;

public class BRChunkDecoder {

    public static CommonChunkData decode(byte[] data, int chunkX, int chunkZ) {
        try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(data))) {
            CommonChunkData chunk = new CommonChunkData(chunkX, chunkZ);
            
            int subchunkCount = in.readUnsignedByte();
            @SuppressWarnings("unused")
            boolean cacheEnabled = in.readUnsignedByte() != 0;
            @SuppressWarnings("unused")
            int subchunkIndex = readVarInt(in); // We ignore this index for now

            for (int i = 0; i <= subchunkCount; i++) {
                readSubchunk(in, chunk);
            }

            int biomeFormat = in.readUnsignedByte(); // 1 = single biome
            if (biomeFormat == 1) {
                int biomeId = readVarInt(in);
                for (int i = 0; i < 1024; i++) {
                    chunk.setBiome(i, biomeId);
                }
            }
            @SuppressWarnings("unused")
            int extraBlockCount = readVarInt(in); // Border blocks — we skip these

            return chunk;
        } catch (IOException e) {
            throw new RuntimeException("Failed to decode Bedrock chunk", e);
        }
    }
    @SuppressWarnings("unused")
    private static void readSubchunk(DataInputStream in, CommonChunkData chunk) throws IOException {
        int version = in.readUnsignedByte(); // 8 for modern Bedrock

        int storageCount = in.readUnsignedByte();
        for (int s = 0; s < storageCount; s++) {
            int bitsPerBlock = in.readUnsignedByte();
            int paletteSize = readVarInt(in);

            Map<Integer, Integer> palette = new HashMap<>();
            for (int i = 0; i < paletteSize; i++) {
                palette.put(i, readVarInt(in)); // reverse mapping from palette index to block ID
            }

            int dataArrayLength = readVarInt(in);
            long[] packedData = new long[dataArrayLength];
            for (int i = 0; i < dataArrayLength; i++) {
                packedData[i] = in.readLong();
            }

            // Unpack blocks
            int[][][] blocks = chunk.getBlocks();
            int index = 0;
            int bitOffset = 0;
            int longIndex = 0;

            for (int y = 0; y < 16; y++) {
                for (int z = 0; z < 16; z++) {
                    for (int x = 0; x < 16; x++) {
                        if (longIndex >= packedData.length) continue;

                        long value = 0;
                        int bitsLeft = bitsPerBlock;

                        while (bitsLeft > 0) {
                            int availableBits = 64 - bitOffset;
                            int bitsToRead = Math.min(bitsLeft, availableBits);
                            long chunkPart = (packedData[longIndex] >>> bitOffset) & ((1L << bitsToRead) - 1);

                            value |= chunkPart << (bitsPerBlock - bitsLeft);
                            bitOffset += bitsToRead;
                            bitsLeft -= bitsToRead;

                            if (bitOffset >= 64) {
                                longIndex++;
                                bitOffset = 0;
                            }
                        }

                        int blockId = palette.getOrDefault((int) value, 0);
                        chunk.setBlock(x, y, z, blockId);
                    }
                }
            }
        }

        // NOTE: Skip lighting read for now (optional to implement next)
    }

    private static int readVarInt(DataInputStream in) throws IOException {
        int value = 0;
        int position = 0;
        byte currentByte;

        while (true) {
            currentByte = in.readByte();
            value |= (currentByte & 0x7F) << position;

            if ((currentByte & 0x80) == 0) break;
            position += 7;
        }

        return value;
    }
}
