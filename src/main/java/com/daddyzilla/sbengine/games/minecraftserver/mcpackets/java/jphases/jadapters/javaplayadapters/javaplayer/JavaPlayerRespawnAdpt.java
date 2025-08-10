package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaplayer;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javaplaypackets.javaplayerpackets.JavaPlayerRespawnPacket;

/**
 * Adapter for Player Respawn packet (ID 0x3D).
 * Sent by the server when a player is respawned.
 */
public class JavaPlayerRespawnAdpt extends JavaPacketAdapter<JavaPlayerRespawnPacket> {

    public JavaPlayerRespawnAdpt() {
        super(new JavaPlayerRespawnPacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        getCorePacket().setDimension(in.readInt());
        getCorePacket().setHashedSeed(in.readLong());
        getCorePacket().setGamemode(in.readByte());
        getCorePacket().setPreviousGamemode(in.readByte());
        getCorePacket().setDebug(in.readBoolean());
        getCorePacket().setFlat(in.readBoolean());
        getCorePacket().setCopyMetadata(in.readBoolean());
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeInt(getCorePacket().getDimension());
        out.writeLong(getCorePacket().getHashedSeed());
        out.writeByte(getCorePacket().getGamemode());
        out.writeByte(getCorePacket().getPreviousGamemode());
        out.writeBoolean(getCorePacket().isDebug());
        out.writeBoolean(getCorePacket().isFlat());
        out.writeBoolean(getCorePacket().isCopyMetadata());
    }
}
