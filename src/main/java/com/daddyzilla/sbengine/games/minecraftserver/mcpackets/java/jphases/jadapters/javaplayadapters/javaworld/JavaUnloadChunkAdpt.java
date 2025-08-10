package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaworld;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.world.CommonUnloadChunkPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;

public class JavaUnloadChunkAdpt extends JavaPacketAdapter<CommonUnloadChunkPacket> {

    public JavaUnloadChunkAdpt() {
        super(new CommonUnloadChunkPacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        CommonUnloadChunkPacket packet = getCorePacket();
        packet.setChunkX(in.readInt());
        packet.setChunkZ(in.readInt());
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        CommonUnloadChunkPacket packet = getCorePacket();
        out.writeInt(packet.getChunkX());
        out.writeInt(packet.getChunkZ());
    }
}
