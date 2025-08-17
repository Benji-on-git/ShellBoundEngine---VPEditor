package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrockadapters.brplayadpts;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork.BedrockPacketAdapter;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.*;
import java.util.UUID;

public class BRBlockPlaceAdpt implements BedrockPacketAdapter<BRBlockPlaceAdpt> {

    private int hand; // 0 = main hand, 1 = offhand
    private long location; // block position encoded as long
    private int face; // 0-5
    private float cursorX;
    private float cursorY;
    private float cursorZ;
    private boolean insideBlock;

    public BRBlockPlaceAdpt() {}

    // Getters & Setters

    public int getHand() {
        return hand;
    }

    public void setHand(int hand) {
        this.hand = hand;
    }

    public long getLocation() {
        return location;
    }

    public void setLocation(long location) {
        this.location = location;
    }

    public int getFace() {
        return face;
    }

    public void setFace(int face) {
        this.face = face;
    }

    public float getCursorX() {
        return cursorX;
    }

    public void setCursorX(float cursorX) {
        this.cursorX = cursorX;
    }

    public float getCursorY() {
        return cursorY;
    }

    public void setCursorY(float cursorY) {
        this.cursorY = cursorY;
    }

    public float getCursorZ() {
        return cursorZ;
    }

    public void setCursorZ(float cursorZ) {
        this.cursorZ = cursorZ;
    }

    public boolean isInsideBlock() {
        return insideBlock;
    }

    public void setInsideBlock(boolean insideBlock) {
        this.insideBlock = insideBlock;
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        hand = VarIntUtils.readVarInt(in);
        location = in.readLong();
        face = in.readByte();
        cursorX = in.readFloat();
        cursorY = in.readFloat();
        cursorZ = in.readFloat();
        insideBlock = in.readBoolean();
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        VarIntUtils.writeVarInt(out, hand);
        out.writeLong(location);
        out.writeByte(face);
        out.writeFloat(cursorX);
        out.writeFloat(cursorY);
        out.writeFloat(cursorZ);
        out.writeBoolean(insideBlock);
    }

    public int getPacketId() {
        return 0x32; // Block Place — protocol 765 (1.20.4)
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

    @Override
    public void handle(UUID playerId) {
        // Optional: Implement handling logic when this packet is received
    }

    @Override
    public BRBlockPlaceAdpt getPacket() {
        return this;
    }
}
