package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaentity;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.entity.CommonSpawnExperienceOrbPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public class JavaSpawnExperienceOrbAdpt extends JavaPacketAdapter<CommonSpawnExperienceOrbPacket> {

    public JavaSpawnExperienceOrbAdpt() {
        super(new CommonSpawnExperienceOrbPacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        CommonSpawnExperienceOrbPacket packet = getCorePacket();

        packet.setEntityId(VarIntUtils.readVarInt(in));
        packet.setX(in.readDouble());
        packet.setY(in.readDouble());
        packet.setZ(in.readDouble());
        packet.setCount(in.readShort());
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        CommonSpawnExperienceOrbPacket packet = getCorePacket();

        VarIntUtils.writeVarInt(out, packet.getEntityId());
        out.writeDouble(packet.getX());
        out.writeDouble(packet.getY());
        out.writeDouble(packet.getZ());
        out.writeShort(packet.getCount());
    }
}
