package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javainventory;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcdata.SBItemStack;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.inventory.SetContainerContentPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;

/**
 * Java adapter for SetContainerContentPacket (server → client).
 */
public class JavaSetContainerContentAdpt extends JavaPacketAdapter<SetContainerContentPacket> {

    public JavaSetContainerContentAdpt() {
        super(new SetContainerContentPacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        int windowId = in.readUnsignedByte();
        core.setWindowId(windowId);

        int itemCount = in.readShort();
        List<SBItemStack> items = new ArrayList<>();
        for (int i = 0; i < itemCount; i++) {
            items.add(readItemStack(in));
        }
        core.setItems(items);
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeByte(core.getWindowId());

        List<SBItemStack> items = core.getItems();
        out.writeShort(items.size());
        for (SBItemStack item : items) {
            writeItemStack(out, item);
        }
    }

    @Override
    public void handle(UUID playerId) {
        System.out.printf("[JavaSetContainerContentAdpt] Container %d contents updated for player %s%n",
                core.getWindowId(), playerId);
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
