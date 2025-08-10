package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javainventory;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.inventory.SetContainerClosePacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;

/**
 * Java adapter for SetContainerClosePacket (server → client).
 */
public class JavaSetContainerCloseAdpt extends JavaPacketAdapter<SetContainerClosePacket> {

    public JavaSetContainerCloseAdpt() {
        super(new SetContainerClosePacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        core.setWindowId(in.readUnsignedByte());
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeByte(core.getWindowId());
    }

    @Override
    public void handle(UUID playerId) {
        System.out.printf("[JavaSetContainerCloseAdpt] Close container window %d for player %s%n",
                core.getWindowId(), playerId);
    }
}
