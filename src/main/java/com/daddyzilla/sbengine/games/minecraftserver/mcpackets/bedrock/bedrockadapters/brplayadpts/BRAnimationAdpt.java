package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrockadapters.brplayadpts;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork.BedrockPacketAdapter;

public class BRAnimationAdpt implements BedrockPacketAdapter<BRAnimationAdpt> {

    private int hand;

    public BRAnimationAdpt() {}

    public BRAnimationAdpt(int hand) {
        this.hand = hand;
    }

    public int getHand() {
        return hand;
    }

    public void setHand(int hand) {
        this.hand = hand;
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        hand = in.readByte();
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeByte(hand);
    }

    @Override
    public void handle(UUID playerId) {
        // Add handling logic if needed
        System.out.println("[BRAnimationAdpt] Player " + playerId + " animation hand: " + hand);
    }

    @Override
    public BRAnimationAdpt getPacket() {
        return this;
    }

    @Override
    public byte[] toBytes() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(baos);

        dos.writeByte((byte) getPacketId());
;
        write(dos);

        dos.flush();
        return baos.toByteArray();
    }

    public int getPacketId() {
        return 0x2C; // Bedrock packet ID for animation
    }
}
