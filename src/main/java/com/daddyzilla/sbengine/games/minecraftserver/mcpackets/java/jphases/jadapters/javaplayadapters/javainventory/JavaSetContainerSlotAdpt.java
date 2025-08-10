package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javainventory;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcdata.SBItemStack;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.inventory.SetContainerSlotPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;

/**
 * Java adapter for SetContainerSlotPacket (server → client).
 */
public class JavaSetContainerSlotAdpt extends JavaPacketAdapter<SetContainerSlotPacket> {

    public JavaSetContainerSlotAdpt() {
        super(new SetContainerSlotPacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        int windowId = in.readUnsignedByte();
        int slot = in.readShort();
        SBItemStack item = readItemStack(in);

        core.setWindowId(windowId);
        core.setSlot(slot);
        core.setItem(item);
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeByte(core.getWindowId());
        out.writeShort(core.getSlot());
        writeItemStack(out, core.getItem());
    }

    @Override
    public void handle(UUID playerId) {
        System.out.printf("[JavaSetContainerSlotAdpt] Container %d slot %d updated for player %s%n",
                core.getWindowId(), core.getSlot(), playerId);
    }

    private SBItemStack readItemStack(DataInputStream in) throws IOException {
        int itemId = in.readInt();
        int count = in.readByte();
        return new SBItemStack(itemId, count);
    }

    private void writeItemStack(DataOutputStream out, SBItemStack item) throws IOException {
        out.writeInt(item.getItemId());
        out.writeByte(item.getCount());
    }
}
