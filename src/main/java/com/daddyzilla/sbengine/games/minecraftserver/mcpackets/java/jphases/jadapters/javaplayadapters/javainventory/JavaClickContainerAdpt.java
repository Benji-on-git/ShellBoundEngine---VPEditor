package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javainventory;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.inventory.ClickContainerPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryInterface.NBTTagInterface;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbdeserializers.nbt.NBTReader;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbdeserializers.nbt.NBTWriter;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public class JavaClickContainerAdpt extends JavaPacketAdapter<ClickContainerPacket> {

    public JavaClickContainerAdpt() {
        super(new ClickContainerPacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        getCorePacket().setWindowId(in.readByte());
        getCorePacket().setStateId(VarIntUtils.readVarInt(in));
        getCorePacket().setSlot(VarIntUtils.readVarInt(in));
        getCorePacket().setButton(in.readByte());
        getCorePacket().setMode(VarIntUtils.readVarInt(in));
        getCorePacket().setActionNumber(in.readShort());

        int itemPresent = in.readByte(); // item presence marker
        if (itemPresent != 0) {
            int itemLength = VarIntUtils.readVarInt(in);
            byte[] itemBytes = new byte[itemLength];
            in.readFully(itemBytes);
            try (DataInputStream itemStream = new DataInputStream(new ByteArrayInputStream(itemBytes))) {
                NBTReader nbtReader = new NBTReader(itemStream);
                NBTTagInterface itemNBT = nbtReader.readTag();
                getCorePacket().setItemNBT(itemNBT);
            }
        } else {
            getCorePacket().setItemNBT(null);
        }
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeByte(getCorePacket().getWindowId());
        VarIntUtils.writeVarInt(out, getCorePacket().getStateId());
        VarIntUtils.writeVarInt(out, getCorePacket().getSlot());
        out.writeByte(getCorePacket().getButton());
        VarIntUtils.writeVarInt(out, getCorePacket().getMode());
        out.writeShort(getCorePacket().getActionNumber());

        NBTTagInterface itemNBT = getCorePacket().getItemNBT();

        if (itemNBT == null) {
            out.writeByte(0); // No item data
        } else {
            out.writeByte(1); // Item data present
            try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
                 DataOutputStream itemOut = new DataOutputStream(baos)) {

                NBTWriter nbtWriter = new NBTWriter(itemOut);
                nbtWriter.writeTag(itemNBT);
                itemOut.flush();

                byte[] bytes = baos.toByteArray();

                VarIntUtils.writeVarInt(out, bytes.length);
                out.write(bytes);
            }
        }
    }

    @Override
    public void handle(java.util.UUID playerId) {
        System.out.println("[ClickContainer] Player " + playerId + " clicked slot " + getCorePacket().getSlot());
    }
}
