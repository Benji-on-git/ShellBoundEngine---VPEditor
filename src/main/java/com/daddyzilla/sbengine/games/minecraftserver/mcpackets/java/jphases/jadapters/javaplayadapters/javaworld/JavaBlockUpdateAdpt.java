package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaworld;

import com.daddyzilla.sbengine.games.minecraftserver.mcdata.SBBlockPosition;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.world.CommonBlockUpdatePacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public class JavaBlockUpdateAdpt extends JavaPacketAdapter<CommonBlockUpdatePacket> {

    public JavaBlockUpdateAdpt() {
        super(new CommonBlockUpdatePacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        int x = in.readInt();
        short y = in.readShort();
        int z = in.readInt();
        int blockStateId = VarIntUtils.readVarInt(in);

        CommonBlockUpdatePacket packet = getCorePacket();
        packet.setPosition(new SBBlockPosition(x, y, z));
        packet.setBlockStateId(blockStateId);
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        CommonBlockUpdatePacket packet = getCorePacket();
        SBBlockPosition pos = packet.getPosition();

        out.writeInt(pos.getX());
        out.writeShort(pos.getY());
        out.writeInt(pos.getZ());
        VarIntUtils.writeVarInt(out, packet.getBlockStateId());
    }
}
