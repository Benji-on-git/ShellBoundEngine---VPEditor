package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.specificphases.brspecific;

import java.io.DataOutputStream;
import java.io.IOException;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.world.CommonChunkData;

public class BRChunkDataPacket {

    private int chunkX;
    private int chunkZ;
    private byte[] payload;
    private boolean fullChunk = true; // Default true for now
    private CommonChunkData chunkData;

    public BRChunkDataPacket(int chunkX, int chunkZ, byte[] payload) {
        this.chunkX = chunkX;
        this.chunkZ = chunkZ;
        this.payload = payload;
    }

    public int getChunkX() {
        return chunkX;
    }

    public int getChunkZ() {
        return chunkZ;
    }

    public byte[] getPayload() {
        return payload;
    }

    public boolean isFullChunk() {
        return fullChunk;
    }

    public void setFullChunk(boolean fullChunk) {
        this.fullChunk = fullChunk;
    }

    public CommonChunkData getChunkData() {
        return chunkData;
    }

    public void setChunkData(CommonChunkData chunkData) {
        this.chunkData = chunkData;
    }

    public void encode(DataOutputStream out) throws IOException {
        out.writeInt(chunkX);
        out.writeInt(chunkZ);
        writeVarInt(out, payload.length);
        out.write(payload);
    }

    private void writeVarInt(DataOutputStream out, int value) throws IOException {
        do {
            byte temp = (byte) (value & 0x7F);
            value >>>= 7;
            if (value != 0) temp |= 0x80;
            out.writeByte(temp);
        } while (value != 0);
    }
}
