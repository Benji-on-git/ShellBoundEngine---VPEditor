package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrockadapters.brplayadpts;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork.BedrockPacketAdapter;

public class BRHeldItemChangeAdpt implements BedrockPacketAdapter<BRHeldItemChangeAdpt> {

    private int slot; // Hotbar slot index

    public BRHeldItemChangeAdpt() {}

    public BRHeldItemChangeAdpt(int slot) {
        this.slot = slot;
    }

    public int getSlot() {
        return slot;
    }

    public void setSlot(int slot) {
        this.slot = slot;
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        slot = in.readByte();
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeByte(slot);
    }

    public int getPacketId() {
        return 0x25;
    }

    @Override
    public byte[] toBytes() throws IOException {
        try (var baos = new java.io.ByteArrayOutputStream();
             var dos = new DataOutputStream(baos)) {
            dos.writeByte((byte) getPacketId());
;
            write(dos);
            dos.flush();
            return baos.toByteArray();
        }
    }

    @Override
    public void handle(UUID playerId) {
        // Implement handling logic here if needed
    }

    @Override
    public BRHeldItemChangeAdpt getPacket() {
        return this;
    }
}
