package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaentity;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.entity.CommonEntityEquipmentPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class JavaEntityEquipmentAdpt extends JavaPacketAdapter<CommonEntityEquipmentPacket> {

    public JavaEntityEquipmentAdpt() {
        super(new CommonEntityEquipmentPacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        CommonEntityEquipmentPacket packet = getCorePacket();

        packet.setEntityId(VarIntUtils.readVarInt(in));

        List<CommonEntityEquipmentPacket.EquipmentSlot> equipmentSlots = new ArrayList<>();

        while (true) {
            int slot = in.readUnsignedByte();
            if (slot == 0xFF) break; // End marker

            // Read item data - you will need to implement your item serialization/deserialization here
            Object item = readItem(in); // Placeholder method

            equipmentSlots.add(new CommonEntityEquipmentPacket.EquipmentSlot(slot, item));
        }

        packet.setEquipmentSlots(equipmentSlots);
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        CommonEntityEquipmentPacket packet = getCorePacket();

        VarIntUtils.writeVarInt(out, packet.getEntityId());

        for (CommonEntityEquipmentPacket.EquipmentSlot slot : packet.getEquipmentSlots()) {
            out.writeByte(slot.getSlot());

            // Write item data - you will need to implement your item serialization here
            writeItem(out, slot.getItem()); // Placeholder method
        }

        out.writeByte(0xFF); // End marker
    }

    private Object readItem(DataInputStream in) throws IOException {
        // TODO: Implement your item deserialization logic here
        // For now, return null or dummy object
        return null;
    }

    private void writeItem(DataOutputStream out, Object item) throws IOException {
        // TODO: Implement your item serialization logic here
        // For now, write nothing
    }
}
