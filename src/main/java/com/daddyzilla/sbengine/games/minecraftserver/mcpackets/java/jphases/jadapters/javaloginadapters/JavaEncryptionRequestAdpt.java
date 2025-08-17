package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaloginadapters;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javaloginpackets.JavaEncryptionRequestPacket;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class JavaEncryptionRequestAdpt extends JavaPacketAdapter<JavaEncryptionRequestPacket> {

    public JavaEncryptionRequestAdpt() {
        super(null);
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        String serverId = readString(in);

        int pubKeyLen = VarIntUtils.readVarInt(in);
        byte[] pubKey = new byte[pubKeyLen];
        in.readFully(pubKey);

        int tokenLen = VarIntUtils.readVarInt(in);
        byte[] token = new byte[tokenLen];
        in.readFully(token);

        this.core = new JavaEncryptionRequestPacket(serverId, pubKey, token);
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        writeString(out, core.getServerId());

        VarIntUtils.writeVarInt(out, core.getPublicKey().length);
        out.write(core.getPublicKey());

        VarIntUtils.writeVarInt(out, core.getVerifyToken().length);
        out.write(core.getVerifyToken());
    }

    private String readString(DataInputStream in) throws IOException {
        int len = VarIntUtils.readVarInt(in);
        byte[] bytes = new byte[len];
        in.readFully(bytes);
        return new String(bytes, StandardCharsets.UTF_8);
    }

    private void writeString(DataOutputStream out, String str) throws IOException {
        byte[] bytes = str.getBytes(StandardCharsets.UTF_8);
        VarIntUtils.writeVarInt(out, bytes.length);
        out.write(bytes);
    }
}