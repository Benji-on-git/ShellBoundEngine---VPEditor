package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaplayer;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.player.CommonRespawnPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public class JavaRespawnAdpt extends JavaPacketAdapter<CommonRespawnPacket> {

    public JavaRespawnAdpt() {
        super(new CommonRespawnPacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        CommonRespawnPacket packet = getCorePacket();

        packet.setDimension(VarIntUtils.readVarInt(in));
        packet.setDifficulty(VarIntUtils.readVarInt(in));
        packet.setGameMode(VarIntUtils.readVarInt(in));
        packet.setPreviousGameMode(VarIntUtils.readVarInt(in));
        packet.setDebug(in.readBoolean());
        packet.setFlat(in.readBoolean());
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        CommonRespawnPacket packet = getCorePacket();

        VarIntUtils.writeVarInt(out, packet.getDimension());
        VarIntUtils.writeVarInt(out, packet.getDifficulty());
        VarIntUtils.writeVarInt(out, packet.getGameMode());
        VarIntUtils.writeVarInt(out, packet.getPreviousGameMode());
        out.writeBoolean(packet.isDebug());
        out.writeBoolean(packet.isFlat());
    }
}
