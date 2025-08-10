package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaaction;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.action.ChatCommandPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;

/**
 * Adapter for ChatCommandPacket (0x03, client → server).
 * Handles slash commands entered by the player.
 */
public class JavaChatCommandAdpt extends JavaPacketAdapter<ChatCommandPacket> {

    public JavaChatCommandAdpt() {
        super(new ChatCommandPacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        ChatCommandPacket packet = getCorePacket();
        packet.setCommand(in.readUTF());
        packet.setTimestamp(in.readLong());
        packet.setSalt(in.readLong());
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        ChatCommandPacket packet = getCorePacket();
        out.writeUTF(packet.getCommand());
        out.writeLong(packet.getTimestamp());
        out.writeLong(packet.getSalt());
    }
}
