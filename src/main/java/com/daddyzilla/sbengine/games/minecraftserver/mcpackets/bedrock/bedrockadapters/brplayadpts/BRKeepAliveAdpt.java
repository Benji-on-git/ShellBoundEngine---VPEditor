package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrockadapters.brplayadpts;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork.BedrockPacketAdapter;

public class BRKeepAliveAdpt implements BedrockPacketAdapter<BRKeepAliveAdpt> {

    private long id;

    public BRKeepAliveAdpt() {}

    public BRKeepAliveAdpt(long id) {
        this.id = id;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        id = in.readLong();
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeLong(id);
    }

    public int getPacketId() {
        return 0x21;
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
        // Implement handling logic if needed
    }

    @Override
    public BRKeepAliveAdpt getPacket() {
        return this;
    }
}
