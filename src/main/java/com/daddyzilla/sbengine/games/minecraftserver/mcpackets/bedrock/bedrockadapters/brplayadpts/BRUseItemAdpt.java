package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrockadapters.brplayadpts;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork.BedrockPacketAdapter;

/**
 * Packet for using an item (client → server).
 * Hand values: 0 = main hand, 1 = offhand.
 */
public class BRUseItemAdpt implements BedrockPacketAdapter<BRUseItemAdpt> {

    private int hand; // 0 = main hand, 1 = offhand

    public BRUseItemAdpt() {}

    public BRUseItemAdpt(int hand) {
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

    public int getPacketId() {
        return 0x2F;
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
        // Optional: implement packet handling logic here if needed
    }

    @Override
    public BRUseItemAdpt getPacket() {
        return this;
    }

    public int getHand() {
        return hand;
    }

    public void setHand(int hand) {
        this.hand = hand;
    }
}
