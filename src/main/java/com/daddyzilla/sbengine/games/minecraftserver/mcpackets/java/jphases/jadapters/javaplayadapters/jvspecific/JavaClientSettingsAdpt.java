package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.jvspecific;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javaplaypackets.jvspecificpackets.JavaClientSettingsPacket;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class JavaClientSettingsAdpt extends JavaPacketAdapter<JavaClientSettingsPacket> {

    public JavaClientSettingsAdpt() {
        super(null);
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        String locale = readString(in);
        byte viewDistance = in.readByte();
        int chatMode = VarIntUtils.readVarInt(in);
        boolean chatColors = in.readBoolean();
        byte skinParts = in.readByte();
        int mainHand = VarIntUtils.readVarInt(in);

        this.core = new JavaClientSettingsPacket(locale, viewDistance, chatMode, chatColors, skinParts, mainHand);
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        writeString(out, core.getLocale());
        out.writeByte(core.getViewDistance());
        VarIntUtils.writeVarInt(out, core.getChatMode());
        out.writeBoolean(core.isChatColors());
        out.writeByte(core.getDisplayedSkinParts());
        VarIntUtils.writeVarInt(out, core.getMainHand());
    }

    private String readString(DataInputStream in) throws IOException {
        int len = VarIntUtils.readVarInt(in);
        byte[] bytes = new byte[len];
        in.readFully(bytes);
        return new String(bytes, StandardCharsets.UTF_8);
    }

    private void writeString(DataOutputStream out, String value) throws IOException {
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        VarIntUtils.writeVarInt(out, bytes.length);
        out.write(bytes);
    }
}
