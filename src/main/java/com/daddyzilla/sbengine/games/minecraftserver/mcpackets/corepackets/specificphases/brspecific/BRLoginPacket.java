package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.specificphases.brspecific;

import java.io.DataInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class BRLoginPacket {

    private String jwt;

    public void decode(DataInputStream in) throws IOException {
        int jwtLength = in.readInt();
        byte[] jwtBytes = new byte[jwtLength];
        in.readFully(jwtBytes);
        this.jwt = new String(jwtBytes, StandardCharsets.UTF_8);
    }

    public String getJwt() {
        return jwt;
    }

    public void setJwt(String jwt) {
        this.jwt = jwt;
    }
}
