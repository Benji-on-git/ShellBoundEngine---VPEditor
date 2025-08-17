package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javaplaypackets.javaworldpackets;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.world.CommonChunkData;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class JavaChunkDecoder {

    public static CommonChunkData decodeChunkSection(byte[] data, int chunkX, int chunkZ) throws IOException {
        try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(data))) {
            CommonChunkData chunk = new CommonChunkData(chunkX, chunkZ);

            // === BLOCK SECTION ===
            int bitsPerBlock = in.readUnsignedByte();
            int paletteSize = VarIntUtils.readVarInt(in);

            List<Integer> palette = new ArrayList<>();
            for (int i = 0; i < paletteSize; i++) {
                palette.add(VarIntUtils.readVarInt(in));
            }

            int dataArrayLength = VarIntUtils.readVarInt(in);
            long[] packed = new long[dataArrayLength];
            for (int i = 0; i < dataArrayLength; i++) {
                packed[i] = in.readLong();
            }

            int[] blockData = unpackBitArray(packed, bitsPerBlock, 4096);
            for (int i = 0; i < blockData.length; i++) {
                int val = palette.get(blockData[i]);
                int x = i & 15;
                int y = (i >> 8) & 15;
                int z = (i >> 4) & 15;
                chunk.setBlock(x, y, z, val);
            }

            // === BIOME SECTION ===
            int biomePaletteSize = VarIntUtils.readVarInt(in);
            List<Integer> biomePalette = new ArrayList<>();
            for (int i = 0; i < biomePaletteSize; i++) {
                biomePalette.add(VarIntUtils.readVarInt(in));
            }

            int biomeLongs = VarIntUtils.readVarInt(in);
            long[] biomePacked = new long[biomeLongs];
            for (int i = 0; i < biomeLongs; i++) {
                biomePacked[i] = in.readLong();
            }

            int biomeBits = Math.max(1, 32 - Integer.numberOfLeadingZeros(biomePaletteSize - 1));
            int[] biomeData = unpackBitArray(biomePacked, biomeBits, 1024);

            for (int i = 0; i < biomeData.length; i++) {
                chunk.setBiome(i, biomePalette.get(biomeData[i]));
            }

            return chunk;
        }
    }

    private static int[] unpackBitArray(long[] data, int bitsPerValue, int expectedLength) {
        int[] result = new int[expectedLength];

        int index = 0;
        int longIndex = 0;
        int bitOffset = 0;

        for (int i = 0; i < expectedLength; i++) {
            long value = 0;
            int bitsRead = 0;

            while (bitsRead < bitsPerValue) {
                if (longIndex >= data.length) break;
                long current = data[longIndex];

                int remaining = 64 - bitOffset;
                int bitsToRead = Math.min(bitsPerValue - bitsRead, remaining);
                long part = (current >>> bitOffset) & ((1L << bitsToRead) - 1);

                value |= part << bitsRead;
                bitsRead += bitsToRead;
                bitOffset += bitsToRead;

                if (bitOffset >= 64) {
                    longIndex++;
                    bitOffset = 0;
                }
            }

            result[index++] = (int) value;
        }

        return result;
    }
}
