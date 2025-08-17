package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaloginadapters;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javaloginpackets.JavaEncryptionResponsePacket;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public class JavaEncryptionResponseAdpt extends JavaPacketAdapter<JavaEncryptionResponsePacket> {

    public JavaEncryptionResponseAdpt() {
        super(null);
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        int secretLen = VarIntUtils.readVarInt(in);
        byte[] sharedSecret = new byte[secretLen];
        in.readFully(sharedSecret);

        int tokenLen = VarIntUtils.readVarInt(in);
        byte[] verifyToken = new byte[tokenLen];
        in.readFully(verifyToken);

        this.core = new JavaEncryptionResponsePacket(sharedSecret, verifyToken);
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        VarIntUtils.writeVarInt(out, core.getSharedSecret().length);
        out.write(core.getSharedSecret());

        VarIntUtils.writeVarInt(out, core.getVerifyToken().length);
        out.write(core.getVerifyToken());
    }
}