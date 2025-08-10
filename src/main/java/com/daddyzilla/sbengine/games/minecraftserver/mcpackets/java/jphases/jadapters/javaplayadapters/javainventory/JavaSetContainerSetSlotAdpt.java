package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javainventory;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.inventory.SetContainerSetSlotPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;

/**
 * Java adapter for SetContainerSetSlotPacket (server → client).
 */
public class JavaSetContainerSetSlotAdpt extends JavaPacketAdapter<SetContainerSetSlotPacket> {

    public JavaSetContainerSetSlotAdpt() {
        super(new SetContainerSetSlotPacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        core.setSlot(in.readUnsignedByte());
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeByte(core.getSlot());
    }

    @Override
    public void handle(UUID playerId) {
        System.out.printf("[JavaSetContainerSetSlotAdpt] Set held slot %d for player %s%n",
                core.getSlot(), playerId);
    }
}
