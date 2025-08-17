package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javastatuspackets;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.status.CommonCookieRequestPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.StringUtil;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

public class JavaCookieRequestAdpt extends JavaPacketAdapter<CommonCookieRequestPacket> {

    public JavaCookieRequestAdpt() {
        super(new CommonCookieRequestPacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        getCorePacket().setJson(StringUtil.readString(in));
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        String json = getCorePacket().getJson();
        StringUtil.writeString(out, json != null ? json : "");
    }

    @Override
    public void handle(UUID uuid) {
        // Handle cookie request logic here if necessary
    }
}
