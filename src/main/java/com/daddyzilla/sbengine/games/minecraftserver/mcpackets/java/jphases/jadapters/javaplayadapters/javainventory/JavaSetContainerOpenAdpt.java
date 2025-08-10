package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javainventory;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.inventory.SetContainerOpenPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;

/**
 * Java adapter for SetContainerOpenPacket (server → client).
 */
public class JavaSetContainerOpenAdpt extends JavaPacketAdapter<SetContainerOpenPacket> {

    public JavaSetContainerOpenAdpt() {
        super(new SetContainerOpenPacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        core.setWindowId(in.readUnsignedByte());
        core.setInventoryType(readString(in));
        core.setWindowTitle(readString(in));
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeByte(core.getWindowId());
        writeString(out, core.getInventoryType());
        writeString(out, core.getWindowTitle());
    }

    @Override
    public void handle(UUID playerId) {
        System.out.printf("[JavaSetContainerOpenAdpt] Open container window %d (%s) with title '%s' for player %s%n",
                core.getWindowId(), core.getInventoryType(), core.getWindowTitle(), playerId);
    }

    private String readString(DataInputStream in) throws IOException {
        int length = in.readUnsignedByte();
        byte[] bytes = new byte[length];
        in.readFully(bytes);
        return new String(bytes, "UTF-8");
    }

    private void writeString(DataOutputStream out, String str) throws IOException {
        byte[] bytes = str.getBytes("UTF-8");
        out.writeByte(bytes.length);
        out.write(bytes);
    }
}
