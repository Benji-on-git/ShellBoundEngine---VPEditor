package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaworld;

import com.daddyzilla.sbengine.games.minecraftserver.mcdata.SBBlockPosition;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.world.CommonMultiBlockUpdatePacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class JavaMultiBlockUpdateAdpt extends JavaPacketAdapter<CommonMultiBlockUpdatePacket> {

    public JavaMultiBlockUpdateAdpt() {
        super(new CommonMultiBlockUpdatePacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        CommonMultiBlockUpdatePacket packet = getCorePacket();

        int chunkX = in.readInt();
        int chunkZ = in.readInt();
        int count = VarIntUtils.readVarInt(in);

        List<CommonMultiBlockUpdatePacket.BlockUpdate> updates = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            int x = in.readByte();       // position offsets within chunk (0-15)
            short y = in.readShort();
            int z = in.readByte();
            int blockStateId = VarIntUtils.readVarInt(in);

            SBBlockPosition pos = new SBBlockPosition(
                (chunkX << 4) + x,
                y,
                (chunkZ << 4) + z
            );

            updates.add(new CommonMultiBlockUpdatePacket.BlockUpdate(pos, blockStateId));
        }

        packet.setChunkX(chunkX);
        packet.setChunkZ(chunkZ);
        packet.setBlockUpdates(updates);
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        CommonMultiBlockUpdatePacket packet = getCorePacket();

        out.writeInt(packet.getChunkX());
        out.writeInt(packet.getChunkZ());

        List<CommonMultiBlockUpdatePacket.BlockUpdate> updates = packet.getBlockUpdates();
        VarIntUtils.writeVarInt(out, updates.size());

        for (CommonMultiBlockUpdatePacket.BlockUpdate update : updates) {
            SBBlockPosition pos = update.getPosition();

            // Calculate local chunk coordinates for x and z
            int localX = pos.getX() & 0xF;
            short y = pos.getY();
            int localZ = pos.getZ() & 0xF;

            out.writeByte(localX);
            out.writeShort(y);
            out.writeByte(localZ);
            VarIntUtils.writeVarInt(out, update.getBlockStateId());
        }
    }
}
