package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrockadapters.brstatusadpts;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork.BedrockPacketAdapter;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

public class BRStatusResponseAdpt implements BedrockPacketAdapter<BRStatusResponseAdpt> {

    private final String json;

    public BRStatusResponseAdpt(String json) {
        this.json = json;
    }

    public BRStatusResponseAdpt() {
        // Default JSON used if none provided
        this.json = """
        {
          "version": {
            "name": "SBEngine 1.20",
            "protocol": 763
          },
          "players": {
            "max": 100,
            "online": 0,
            "sample": []
          },
          "description": {
            "text": "Welcome to SBEngine!"
          }
        }
        """;
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        // Server-to-client only, not expected to be read
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        writeString(out, json);
    }

    public int getPacketId() {
        return 0x00;
    }

    @Override
    public byte[] toBytes() throws IOException {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             DataOutputStream dos = new DataOutputStream(baos)) {

            VarIntUtils.writeVarInt(dos, getPacketId()); // write ID as VarInt
            write(dos); // writes the JSON string

            dos.flush();
            return baos.toByteArray();

        }
    }

    private void writeString(DataOutputStream out, String str) throws IOException {
        byte[] bytes = str.getBytes(StandardCharsets.UTF_8);
        VarIntUtils.writeVarInt(out, bytes.length);
        out.write(bytes);
    }

    @Override
    public void handle(UUID playerId) {
        // Optional: implement if you want to handle this packet upon receipt
    }

    @Override
    public BRStatusResponseAdpt getPacket() {
        return this;
    }
}
