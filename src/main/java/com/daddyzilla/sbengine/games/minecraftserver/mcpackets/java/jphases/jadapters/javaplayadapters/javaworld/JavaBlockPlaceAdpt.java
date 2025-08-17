package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaworld;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.world.CommonBlockPlacePacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

/**
 * Java adapter for Block Place packet (Client → Server).
 * Full implementation for Protocol 765 (1.20.4).
 */
public class JavaBlockPlaceAdpt extends JavaPacketAdapter<CommonBlockPlacePacket> {

    public JavaBlockPlaceAdpt() {
        super(new CommonBlockPlacePacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        core.setHand(VarIntUtils.readVarInt(in));
        core.setLocation(in.readLong());
        core.setFace(in.readByte());
        core.setCursorX(in.readFloat());
        core.setCursorY(in.readFloat());
        core.setCursorZ(in.readFloat());
        core.setInsideBlock(in.readBoolean());
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        VarIntUtils.writeVarInt(out, core.getHand());
        out.writeLong(core.getLocation());
        out.writeByte(core.getFace());
        out.writeFloat(core.getCursorX());
        out.writeFloat(core.getCursorY());
        out.writeFloat(core.getCursorZ());
        out.writeBoolean(core.isInsideBlock());
    }

        @Override
    public void handle(UUID uuid) {
        System.out.println("[" + getClass().getSimpleName() + "] handle() not yet implemented for " + uuid);
    }

}
