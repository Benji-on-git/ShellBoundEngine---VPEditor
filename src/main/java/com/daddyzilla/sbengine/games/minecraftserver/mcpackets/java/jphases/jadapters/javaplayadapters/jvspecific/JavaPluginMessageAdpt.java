package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.jvspecific;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javaplaypackets.jvspecificpackets.JavaPluginMessagePacket;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class JavaPluginMessageAdpt extends JavaPacketAdapter<JavaPluginMessagePacket> {

    public JavaPluginMessageAdpt() {
        super(new JavaPluginMessagePacket("", new byte[0]));
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        String channel = readString(in);
        int length = in.readUnsignedShort(); // Plugin message payload size
        byte[] data = new byte[length];
        in.readFully(data);
        setCorePacket(new JavaPluginMessagePacket(channel, data));
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        writeString(out, getCorePacket().getChannel());
        byte[] data = getCorePacket().getData();
        out.writeShort(data.length);
        out.write(data);
    }

    private String readString(DataInputStream in) throws IOException {
        int length = VarIntUtils.readVarInt(in);
        byte[] bytes = new byte[length];
        in.readFully(bytes);
        return new String(bytes, StandardCharsets.UTF_8);
    }

    private void writeString(DataOutputStream out, String value) throws IOException {
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        VarIntUtils.writeVarInt(out, bytes.length);
        out.write(bytes);
    }

}
