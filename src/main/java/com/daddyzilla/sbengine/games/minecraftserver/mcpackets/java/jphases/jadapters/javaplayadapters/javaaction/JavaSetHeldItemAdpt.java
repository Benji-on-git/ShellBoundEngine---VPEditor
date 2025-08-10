package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaaction;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.action.CommonSetHeldItemPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;

public class JavaSetHeldItemAdpt extends JavaPacketAdapter<CommonSetHeldItemPacket> {

    public JavaSetHeldItemAdpt() {
        super(new CommonSetHeldItemPacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        CommonSetHeldItemPacket packet = getCorePacket();
        packet.setSlot(in.readByte());
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        CommonSetHeldItemPacket packet = getCorePacket();
        out.writeByte(packet.getSlot());
    }
}
