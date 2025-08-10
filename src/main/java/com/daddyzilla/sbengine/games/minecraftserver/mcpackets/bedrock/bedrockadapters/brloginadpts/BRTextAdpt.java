package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrockadapters.brloginadpts;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork.BedrockPacketAdapter;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.specificphases.brspecific.BRTextPacket;

public class BRTextAdpt implements BedrockPacketAdapter<BRTextPacket> {

    private final BRTextPacket packet;

    public BRTextAdpt() {
        this.packet = new BRTextPacket();
    }

    public BRTextAdpt(String message) {
        this.packet = new BRTextPacket(message);
    }

    public BRTextAdpt(BRTextPacket packet) {
        this.packet = packet;
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        // Read message string from input stream
        String message = in.readUTF();
        packet.setMessage(message);
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        // Write message string to output stream
        out.writeUTF(packet.getMessage());
    }

    @Override
    public byte[] toBytes() throws IOException {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             DataOutputStream dos = new DataOutputStream(baos)) {

            dos.writeByte(getPacketId()); // Write packet ID first
            write(dos);                   // Then write the packet data
            dos.flush();

            return baos.toByteArray();
        }
    }

    @Override
    public void handle(UUID playerId) {
        System.out.println("[BedrockChat] <" + playerId + ">: " + packet.getMessage());
    }

    @Override
    public BRTextPacket getPacket() {
        return packet;
    }

    @Override
    public int getPacketId() {
        return 0x04;
    }
}
