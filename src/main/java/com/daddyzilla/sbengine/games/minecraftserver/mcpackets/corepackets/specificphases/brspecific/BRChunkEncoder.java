package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.specificphases.brspecific;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.world.CommonChunkData;

public class BRChunkEncoder {

    public static byte[] encode(CommonChunkData chunk) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             DataOutputStream out = new DataOutputStream(baos)) {

            // === Bedrock Chunk Header ===
            out.writeByte(0); // Subchunk count (0 = 1 subchunk)
            out.writeByte(0); // Cache enabled = false
            writeVarInt(out, 0); // Subchunk index = 0

            // === Subchunk Data ===
            writeSubchunk(out, chunk);

            // === Biome IDs ===
            out.writeByte(1); // Biome format: Single biome value
            writeVarInt(out, chunk.getBiome(0)); // Placeholder biome ID

            // === Border Blocks ===
            writeVarInt(out, 0); // No extra border blocks

            out.flush();
            return baos.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("Failed to encode chunk for Bedrock", e);
        }
    }

    private static void writeSubchunk(DataOutputStream out, CommonChunkData chunk) throws IOException {
        out.writeByte(8); // Subchunk version (Bedrock 1.20.80+)

        // === Build palette and flatten chunk ===
        Map<Integer, Integer> paletteMap = new HashMap<>();
        int nextRuntimeId = 0;

        int[][][] blocks = chunk.getBlocks();
        int[] flatData = new int[4096];
        int index = 0;

        for (int y = 0; y < 16; y++) {
            for (int z = 0; z < 16; z++) {
                for (int x = 0; x < 16; x++) {
                    int blockId = blocks[x][y][z];
                    if (!paletteMap.containsKey(blockId)) {
                        paletteMap.put(blockId, nextRuntimeId++);
                    }
                    flatData[index++] = paletteMap.get(blockId);
                }
            }
        }

        int bitsPerBlock = Math.max(4, Integer.SIZE - Integer.numberOfLeadingZeros(paletteMap.size() - 1));
        out.writeByte(1); // Storage count
        out.writeByte(bitsPerBlock); // Bits per block
        writeVarInt(out, paletteMap.size()); // Palette size

        // Use runtime ID mapper
        for (int blockId : paletteMap.keySet()) {
            int runtimeId = BlockRuntimeIdRegistry.getBedrockRuntimeId(blockId);
            writeVarInt(out, runtimeId);
        }

        // === Bit-pack the block data ===
        int longsNeeded = (bitsPerBlock * 4096 + 63) / 64;
        writeVarInt(out, longsNeeded);

        long buffer = 0;
        int bitCount = 0;

        for (int value : flatData) {
            buffer |= ((long) value << bitCount);
            bitCount += bitsPerBlock;

            while (bitCount >= 64) {
                out.writeLong(buffer & 0xFFFFFFFFFFFFFFFFL);
                buffer >>>= 64;
                bitCount -= 64;
            }
        }

        if (bitCount > 0) {
            out.writeLong(buffer);
        }

        // === Sky light ===
        byte[][][] skyLight = chunk.getSkyLightData();
        for (int y = 0; y < 256; y += 2) {
            for (int z = 0; z < 16; z++) {
                for (int x = 0; x < 16; x++) {
                    byte b1 = skyLight[x][y][z];
                    byte b2 = (y + 1 < 256) ? skyLight[x][y + 1][z] : 0;
                    out.writeByte((b2 << 4 | b1) & 0xFF);
                }
            }
        }

        // === Block light ===
        byte[][][] blockLight = chunk.getBlockLightData();
        for (int y = 0; y < 256; y += 2) {
            for (int z = 0; z < 16; z++) {
                for (int x = 0; x < 16; x++) {
                    byte b1 = blockLight[x][y][z];
                    byte b2 = (y + 1 < 256) ? blockLight[x][y + 1][z] : 0;
                    out.writeByte((b2 << 4 | b1) & 0xFF);
                }
            }
        }
    }

    private static void writeVarInt(DataOutputStream out, int value) throws IOException {
        while ((value & -128) != 0) {
            out.writeByte((value & 127) | 128);
            value >>>= 7;
        }
        out.writeByte(value);
    }

    // Placeholder mapping stub
    public static class BlockRuntimeIdRegistry {
        public static int getBedrockRuntimeId(int blockId) {
            // TODO: Replace with real mapping logic
            return blockId;
        }
    }
}
