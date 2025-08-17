package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaworld;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.world.CommonUpdateLightPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public class JavaUpdateLightAdpt extends JavaPacketAdapter<CommonUpdateLightPacket> {

    public JavaUpdateLightAdpt() {
        super(new CommonUpdateLightPacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        CommonUpdateLightPacket packet = getCorePacket();

        packet.setChunkX(in.readInt());
        packet.setChunkZ(in.readInt());
        packet.setTrustEdges(in.readBoolean());

        packet.setSkyLightMask(in.readLong());
        packet.setBlockLightMask(in.readLong());
        packet.setEmptySkyLightMask(in.readLong());
        packet.setEmptyBlockLightMask(in.readLong());

        int skyLightCount = Long.bitCount(packet.getSkyLightMask());
        byte[][] skyLightArrays = new byte[skyLightCount][];
        for (int i = 0; i < skyLightCount; i++) {
            int length = VarIntUtils.readVarInt(in);
            byte[] data = new byte[length];
            in.readFully(data);
            skyLightArrays[i] = data;
        }
        packet.setSkyLightArrays(skyLightArrays);

        int blockLightCount = Long.bitCount(packet.getBlockLightMask());
        byte[][] blockLightArrays = new byte[blockLightCount][];
        for (int i = 0; i < blockLightCount; i++) {
            int length = VarIntUtils.readVarInt(in);
            byte[] data = new byte[length];
            in.readFully(data);
            blockLightArrays[i] = data;
        }
        packet.setBlockLightArrays(blockLightArrays);
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        CommonUpdateLightPacket packet = getCorePacket();

        out.writeInt(packet.getChunkX());
        out.writeInt(packet.getChunkZ());
        out.writeBoolean(packet.isTrustEdges());

        out.writeLong(packet.getSkyLightMask());
        out.writeLong(packet.getBlockLightMask());
        out.writeLong(packet.getEmptySkyLightMask());
        out.writeLong(packet.getEmptyBlockLightMask());

        byte[][] skyLightArrays = packet.getSkyLightArrays();
        if (skyLightArrays != null) {
            for (byte[] arr : skyLightArrays) {
                VarIntUtils.writeVarInt(out, arr.length);
                out.write(arr);
            }
        }

        byte[][] blockLightArrays = packet.getBlockLightArrays();
        if (blockLightArrays != null) {
            for (byte[] arr : blockLightArrays) {
                VarIntUtils.writeVarInt(out, arr.length);
                out.write(arr);
            }
        }
    }
}
