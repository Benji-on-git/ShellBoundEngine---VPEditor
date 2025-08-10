package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrockadapters.brplayadpts;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork.BedrockPacketAdapter;

public class BRPlayerAbilitiesAdpt implements BedrockPacketAdapter<BRPlayerAbilitiesAdpt> {

    private byte flags; // Bitfield

    public BRPlayerAbilitiesAdpt() {}

    public BRPlayerAbilitiesAdpt(byte flags) {
        this.flags = flags;
    }

    public byte getFlags() {
        return flags;
    }

    public void setFlags(byte flags) {
        this.flags = flags;
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        flags = in.readByte();
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeByte(flags);
    }

    public int getPacketId() {
        return 0x32;
    }

    @Override
    public byte[] toBytes() throws IOException {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             DataOutputStream dos = new DataOutputStream(baos)) {
            dos.writeByte((byte) getPacketId());
;
            write(dos);
            dos.flush();
            return baos.toByteArray();
        }
    }

    @Override
    public void handle(UUID playerId) {
        // Optional: Implement logic when this packet is handled
    }

    @Override
    public BRPlayerAbilitiesAdpt getPacket() {
        return this;
    }
}
