package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaenvironment;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.environment.CommonTimeUpdatePacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;

public class JavaTimeUpdateAdpt extends JavaPacketAdapter<CommonTimeUpdatePacket> {

    public JavaTimeUpdateAdpt() {
        super(new CommonTimeUpdatePacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        CommonTimeUpdatePacket packet = getCorePacket();
        packet.setWorldAge(in.readLong());
        packet.setTimeOfDay(in.readLong());
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        CommonTimeUpdatePacket packet = getCorePacket();
        out.writeLong(packet.getWorldAge());
        out.writeLong(packet.getTimeOfDay());
    }
}
