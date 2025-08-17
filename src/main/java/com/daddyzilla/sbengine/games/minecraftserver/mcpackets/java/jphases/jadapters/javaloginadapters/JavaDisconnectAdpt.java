package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaloginadapters;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.login.CommonDisconnectPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.StringUtil;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public class JavaDisconnectAdpt extends JavaPacketAdapter<CommonDisconnectPacket> {

    public JavaDisconnectAdpt() {
        super(new CommonDisconnectPacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        getCorePacket().setReason(StringUtil.readString(in));
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        String reason = getCorePacket().getReason();
        StringUtil.writeString(out, reason != null ? reason : "");
    }
}
