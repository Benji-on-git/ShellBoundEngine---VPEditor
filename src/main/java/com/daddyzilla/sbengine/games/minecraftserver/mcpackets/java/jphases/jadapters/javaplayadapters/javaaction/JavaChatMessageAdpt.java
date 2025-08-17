package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaaction;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.action.ChatMessagePacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * Java adapter for Chat Message packet (Client → Server).
 */
public class JavaChatMessageAdpt extends JavaPacketAdapter<ChatMessagePacket> {

    public JavaChatMessageAdpt() {
        super(new ChatMessagePacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        int length = VarIntUtils.readVarInt(in);
        byte[] bytes = new byte[length];
        in.readFully(bytes);
        core.setMessage(new String(bytes, StandardCharsets.UTF_8));
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        byte[] bytes = core.getMessage().getBytes(StandardCharsets.UTF_8);
        VarIntUtils.writeVarInt(out, bytes.length);
        out.write(bytes);
    }

        @Override
    public void handle(UUID uuid) {
        System.out.println("[" + getClass().getSimpleName() + "] handle() not yet implemented for " + uuid);
    }

}
