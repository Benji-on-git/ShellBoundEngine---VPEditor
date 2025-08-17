package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaplayer;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.player.ClientInformationPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.StringUtil;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/**
 * Adapter for ClientInformationPacket (0x05, client → server).
 * Contains client-side settings such as locale, view distance, chat mode, etc.
 */
public class JavaClientInformationAdpt extends JavaPacketAdapter<ClientInformationPacket> {

    public JavaClientInformationAdpt() {
        super(new ClientInformationPacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        ClientInformationPacket packet = getCorePacket();
        packet.setLocale(StringUtil.readString(in));
        packet.setViewDistance(VarIntUtils.readVarInt(in));
        packet.setChatMode(VarIntUtils.readVarInt(in));
        packet.setChatColors(in.readBoolean());
        packet.setDisplayedSkinParts(in.readUnsignedByte());
        packet.setMainHand(VarIntUtils.readVarInt(in));
        packet.setTextFilteringEnabled(in.readBoolean());
        packet.setAllowsServerListings(in.readBoolean());
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        ClientInformationPacket packet = getCorePacket();
        StringUtil.writeString(out, packet.getLocale());
        VarIntUtils.writeVarInt(out, packet.getViewDistance());
        VarIntUtils.writeVarInt(out, packet.getChatMode());
        out.writeBoolean(packet.isChatColors());
        out.writeByte(packet.getDisplayedSkinParts());
        VarIntUtils.writeVarInt(out, packet.getMainHand());
        out.writeBoolean(packet.isTextFilteringEnabled());
        out.writeBoolean(packet.isAllowsServerListings());
    }
}
