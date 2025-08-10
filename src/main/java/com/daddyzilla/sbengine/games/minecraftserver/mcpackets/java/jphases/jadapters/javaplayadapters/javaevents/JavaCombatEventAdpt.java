package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaevents;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.events.CommonCombatEventPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;

public class JavaCombatEventAdpt extends JavaPacketAdapter<CommonCombatEventPacket> {

    public JavaCombatEventAdpt() {
        super(new CommonCombatEventPacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        CommonCombatEventPacket packet = getCorePacket();

        packet.setEventType(in.readInt());

        if (packet.getEventType() == CommonCombatEventPacket.END_COMBAT) {
            packet.setDuration(in.readInt());
        }

        if (packet.getEventType() == CommonCombatEventPacket.ENTITY_DEAD) {
            long msb = in.readLong();
            long lsb = in.readLong();
            packet.setEntityId(new UUID(msb, lsb));
        }
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        CommonCombatEventPacket packet = getCorePacket();

        out.writeInt(packet.getEventType());

        if (packet.getEventType() == CommonCombatEventPacket.END_COMBAT) {
            out.writeInt(packet.getDuration());
        }

        if (packet.getEventType() == CommonCombatEventPacket.ENTITY_DEAD) {
            UUID uuid = packet.getEntityId();
            out.writeLong(uuid.getMostSignificantBits());
            out.writeLong(uuid.getLeastSignificantBits());
        }
    }
}
