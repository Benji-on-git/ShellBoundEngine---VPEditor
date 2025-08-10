package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javainventory;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.inventory.SetContainerPropertyPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;

/**
 * Java adapter for SetContainerPropertyPacket (server → client).
 */
public class JavaSetContainerPropertyAdpt extends JavaPacketAdapter<SetContainerPropertyPacket> {

    public JavaSetContainerPropertyAdpt() {
        super(new SetContainerPropertyPacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        core.setWindowId(in.readUnsignedByte());
        core.setProperty(in.readShort());
        core.setValue(in.readShort());
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeByte(core.getWindowId());
        out.writeShort(core.getProperty());
        out.writeShort(core.getValue());
    }

    @Override
    public void handle(UUID playerId) {
        System.out.printf("[JavaSetContainerPropertyAdpt] Container %d property %d updated to %d for player %s%n",
                core.getWindowId(), core.getProperty(), core.getValue(), playerId);
    }
}
