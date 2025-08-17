package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaentity;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.entity.CommonSpawnLivingEntityPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

public class JavaSpawnLivingEntityAdpt extends JavaPacketAdapter<CommonSpawnLivingEntityPacket> {

    public JavaSpawnLivingEntityAdpt() {
        super(new CommonSpawnLivingEntityPacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        CommonSpawnLivingEntityPacket packet = getCorePacket();

        packet.setEntityId(VarIntUtils.readVarInt(in));

        long msb = in.readLong();
        long lsb = in.readLong();
        packet.setUniqueId(new UUID(msb, lsb));

        packet.setX(in.readDouble());
        packet.setY(in.readDouble());
        packet.setZ(in.readDouble());

        packet.setPitch(in.readByte() * 360f / 256f);
        packet.setYaw(in.readByte() * 360f / 256f);

        packet.setEntityType(VarIntUtils.readVarInt(in));

        packet.setVelocityX(in.readShort() / 8000.0);
        packet.setVelocityY(in.readShort() / 8000.0);
        packet.setVelocityZ(in.readShort() / 8000.0);

        packet.setHeadPitch(in.readByte() * 360f / 256f);

        packet.setHealth(in.readFloat());
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        CommonSpawnLivingEntityPacket packet = getCorePacket();

        VarIntUtils.writeVarInt(out, packet.getEntityId());

        UUID uuid = packet.getUniqueId();
        out.writeLong(uuid.getMostSignificantBits());
        out.writeLong(uuid.getLeastSignificantBits());

        out.writeDouble(packet.getX());
        out.writeDouble(packet.getY());
        out.writeDouble(packet.getZ());

        out.writeByte((byte) (packet.getPitch() * 256 / 360));
        out.writeByte((byte) (packet.getYaw() * 256 / 360));

        VarIntUtils.writeVarInt(out, packet.getEntityType());

        out.writeShort((short) (packet.getVelocityX() * 8000));
        out.writeShort((short) (packet.getVelocityY() * 8000));
        out.writeShort((short) (packet.getVelocityZ() * 8000));

        out.writeByte((byte) (packet.getHeadPitch() * 256 / 360));

        out.writeFloat(packet.getHealth());
    }
}
