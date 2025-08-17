package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaanim;

import com.daddyzilla.sbengine.games.minecraftserver.mcdata.SBBlockPosition;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.anim.CommonBlockBreakAnimationPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public class JavaBlockBreakAnimationAdpt extends JavaPacketAdapter<CommonBlockBreakAnimationPacket> {

    public JavaBlockBreakAnimationAdpt() {
        super(new CommonBlockBreakAnimationPacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        CommonBlockBreakAnimationPacket packet = getCorePacket();

        packet.setEntityId(VarIntUtils.readVarInt(in));

        int x = in.readInt();
        int y = in.readUnsignedByte();
        int z = in.readInt();
        packet.setPosition(new SBBlockPosition(x, (short) y, z));

        packet.setStage(in.readUnsignedByte());
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        CommonBlockBreakAnimationPacket packet = getCorePacket();

        VarIntUtils.writeVarInt(out, packet.getEntityId());

        SBBlockPosition pos = packet.getPosition();
        out.writeInt(pos.getX());
        out.writeByte(pos.getY());
        out.writeInt(pos.getZ());

        out.writeByte(packet.getStage());
    }
}
