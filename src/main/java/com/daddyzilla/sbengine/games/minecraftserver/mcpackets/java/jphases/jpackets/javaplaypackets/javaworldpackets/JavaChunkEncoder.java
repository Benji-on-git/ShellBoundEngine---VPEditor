package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javaplaypackets.javaworldpackets;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.world.CommonChunkData;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class JavaChunkEncoder {

    public static byte[] encodeHeightmapAsNBT(CommonChunkData data) {
        System.out.println("[Encoder] Writing heightmap NBT...");

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(baos);
        try {
            out.writeByte(0x0A); // TAG_Compound
            out.writeShort(0);   // Root name length

            out.writeByte(0x0A); // TAG_Compound "MOTION_BLOCKING"
            out.writeShort(16);
            out.writeBytes("MOTION_BLOCKING");

            out.writeByte(0x09); // TAG_Long_Array
            out.writeShort(0);   // Name length
            out.writeInt(1);     // One long entry
            out.writeLong(0);    // Dummy heightmap bits

            out.writeByte(0x00); // TAG_End

            out.flush();
            System.out.println("[Encoder] Heightmap NBT length = " + baos.size());
            return baos.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("Failed to encode Java heightmap", e);
        }
    }

    public static byte[] encodeChunkSection(CommonChunkData data) throws IOException {
        System.out.println("[Encoder] Starting chunk section encoding...");

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(baos);

        // === BLOCKS ===
        System.out.println("[Encoder] Building block palette...");
        Map<Integer, Integer> palette = new HashMap<>();
        int[][][] blocks = data.getBlocks();
        int[] flatData = new int[4096];
        int nextId = 0;
        int idx = 0;

        for (int y = 0; y < 16; y++) {
            for (int z = 0; z < 16; z++) {
                for (int x = 0; x < 16; x++) {
                    int blockId = blocks[x][y][z];
                    if (!palette.containsKey(blockId)) {
                        palette.put(blockId, nextId++);
                    }
                    flatData[idx++] = palette.get(blockId);
                }
            }
        }

        int bitsPerBlock = Math.max(4, 32 - Integer.numberOfLeadingZeros(palette.size() - 1));
        out.writeByte(bitsPerBlock);
        VarIntUtils.writeVarInt(out, palette.size());
        for (int key : palette.keySet()) {
            VarIntUtils.writeVarInt(out, key);
        }
        System.out.println("[Encoder] Block palette size = " + palette.size());

        int longsNeeded = (bitsPerBlock * 4096 + 63) / 64;
        VarIntUtils.writeVarInt(out, longsNeeded);
        System.out.println("[Encoder] Block data longs = " + longsNeeded);

        long buffer = 0;
        int bitCount = 0;
        for (int value : flatData) {
            buffer |= ((long) value << bitCount);
            bitCount += bitsPerBlock;
            if (bitCount >= 64) {
                out.writeLong(buffer);
                buffer >>>= 64;
                bitCount -= 64;
            }
        }
        if (bitCount > 0) out.writeLong(buffer);

        // === BIOMES ===
        System.out.println("[Encoder] Building biome palette...");
        Map<Integer, Integer> biomePalette = new HashMap<>();
        int[] biomes = data.getBiomeIds();
        int[] biomeData = new int[1024];
        int biomeNext = 0;
        for (int i = 0; i < 1024; i++) {
            int biome = biomes[i];
            if (!biomePalette.containsKey(biome)) {
                biomePalette.put(biome, biomeNext++);
            }
            biomeData[i] = biomePalette.get(biome);
        }

        VarIntUtils.writeVarInt(out, biomePalette.size());
        for (int b : biomePalette.keySet()) {
            VarIntUtils.writeVarInt(out, b);
        }
        System.out.println("[Encoder] Biome palette size = " + biomePalette.size());

        int biomeBits = Math.max(1, 32 - Integer.numberOfLeadingZeros(biomePalette.size() - 1));
        int biomeLongs = (biomeBits * 1024 + 63) / 64;
        VarIntUtils.writeVarInt(out, biomeLongs);
        System.out.println("[Encoder] Biome data longs = " + biomeLongs);

        buffer = 0;
        bitCount = 0;
        for (int val : biomeData) {
            buffer |= ((long) val << bitCount);
            bitCount += biomeBits;
            if (bitCount >= 64) {
                out.writeLong(buffer);
                buffer >>>= 64;
                bitCount -= 64;
            }
        }
        if (bitCount > 0) out.writeLong(buffer);

        // === LIGHTING ===
        System.out.println("[Encoder] Writing lighting data...");
        byte[][][] sky = data.getSkyLightData();
        byte[][][] block = data.getBlockLightData();
        writeNibbleArray(out, sky);
        writeNibbleArray(out, block);

        out.flush();
        byte[] result = baos.toByteArray();
        System.out.println("[Encoder] Final chunk section size: " + result.length + " bytes");

        return result;
    }

    private static void writeNibbleArray(DataOutputStream out, byte[][][] light) throws IOException {
        System.out.println("[Encoder] Packing 2048 lighting nibbles...");

        for (int i = 0; i < 2048; i++) {
            int x = (i >> 0) & 0xF;
            int y = (i >> 8) & 0xF;
            int z = (i >> 4) & 0xF;
            byte l1 = light[x][y * 16 + z][z];
            i++;
            if (i < 2048) {
                int x2 = (i >> 0) & 0xF;
                int y2 = (i >> 8) & 0xF;
                int z2 = (i >> 4) & 0xF;
                byte l2 = light[x2][y2 * 16 + z2][z2];
                out.writeByte((l2 << 4 & 0xF0) | (l1 & 0x0F));
            } else {
                out.writeByte(l1 & 0x0F);
            }
        }

        System.out.println("[Encoder] Lighting nibble array written.");
    }
}
