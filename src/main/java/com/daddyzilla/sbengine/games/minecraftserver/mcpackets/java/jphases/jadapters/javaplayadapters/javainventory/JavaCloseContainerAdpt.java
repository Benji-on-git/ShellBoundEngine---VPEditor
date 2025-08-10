package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javainventory;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.inventory.CloseContainerPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;

public class JavaCloseContainerAdpt extends JavaPacketAdapter<CloseContainerPacket> {

    public JavaCloseContainerAdpt() {
        super(new CloseContainerPacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        getCorePacket().setWindowId(in.readUnsignedByte());
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeByte(getCorePacket().getWindowId());
    }

    @Override
    public void handle(java.util.UUID playerId) {
        System.out.println("[CloseContainer] Player " + playerId + " closed container window " + getCorePacket().getWindowId());
    }
}
