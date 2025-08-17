package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaloginadapters;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.login.CommonLoginPluginRequestPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.StringUtil;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public class JavaLoginPluginRequestAdpt extends JavaPacketAdapter<CommonLoginPluginRequestPacket> {

    public JavaLoginPluginRequestAdpt() {
        super(new CommonLoginPluginRequestPacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        int messageId = StringUtil.readVarInt(in);
        int dataLength = StringUtil.readVarInt(in);
        byte[] data = new byte[dataLength];
        in.readFully(data);

        getCorePacket().setMessageId(messageId);
        getCorePacket().setData(data);
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        CommonLoginPluginRequestPacket packet = getCorePacket();
        StringUtil.writeVarInt(out, packet.getMessageId());
        byte[] data = packet.getData();
        if (data == null) data = new byte[0];
        StringUtil.writeVarInt(out, data.length);
        out.write(data);
    }
}
