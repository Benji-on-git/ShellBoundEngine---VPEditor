package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaworld;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.world.CommonWorldBorderPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public class JavaWorldBorderAdpt extends JavaPacketAdapter<CommonWorldBorderPacket> {

    public JavaWorldBorderAdpt() {
        super(new CommonWorldBorderPacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        CommonWorldBorderPacket packet = getCorePacket();

        packet.setAction(VarIntUtils.readVarInt(in));

        switch (packet.getAction()) {
            case 0: // Set size
                packet.setNewSize(in.readDouble());
                break;
            case 1: // Lerp size
                packet.setOldSize(in.readDouble());
                packet.setNewSize(in.readDouble());
                packet.setLerpTime(in.readLong());
                break;
            case 2: // Set center
                packet.setCenterX(in.readDouble());
                packet.setCenterZ(in.readDouble());
                break;
            case 3: // Initialize
                packet.setCenterX(in.readDouble());
                packet.setCenterZ(in.readDouble());
                packet.setOldSize(in.readDouble());
                packet.setNewSize(in.readDouble());
                packet.setLerpTime(in.readLong());
                packet.setWarningBlocks(VarIntUtils.readVarInt(in));
                packet.setWarningTime(VarIntUtils.readVarInt(in));
                break;
            case 4: // Set warning time
                packet.setWarningTime(VarIntUtils.readVarInt(in));
                break;
            case 5: // Set warning blocks
                packet.setWarningBlocks(VarIntUtils.readVarInt(in));
                break;
            default:
                throw new IOException("Unknown World Border action: " + packet.getAction());
        }
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        CommonWorldBorderPacket packet = getCorePacket();

        VarIntUtils.writeVarInt(out, packet.getAction());

        switch (packet.getAction()) {
            case 0: // Set size
                out.writeDouble(packet.getNewSize());
                break;
            case 1: // Lerp size
                out.writeDouble(packet.getOldSize());
                out.writeDouble(packet.getNewSize());
                out.writeLong(packet.getLerpTime());
                break;
            case 2: // Set center
                out.writeDouble(packet.getCenterX());
                out.writeDouble(packet.getCenterZ());
                break;
            case 3: // Initialize
                out.writeDouble(packet.getCenterX());
                out.writeDouble(packet.getCenterZ());
                out.writeDouble(packet.getOldSize());
                out.writeDouble(packet.getNewSize());
                out.writeLong(packet.getLerpTime());
                VarIntUtils.writeVarInt(out, packet.getWarningBlocks());
                VarIntUtils.writeVarInt(out, packet.getWarningTime());
                break;
            case 4: // Set warning time
                VarIntUtils.writeVarInt(out, packet.getWarningTime());
                break;
            case 5: // Set warning blocks
                VarIntUtils.writeVarInt(out, packet.getWarningBlocks());
                break;
            default:
                throw new IOException("Unknown World Border action: " + packet.getAction());
        }
    }
}
