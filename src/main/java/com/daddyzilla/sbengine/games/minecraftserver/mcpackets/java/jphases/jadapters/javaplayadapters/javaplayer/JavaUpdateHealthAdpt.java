package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaplayer;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javaplaypackets.javaplayerpackets.JavaUpdateHealthPacket;

/**
 * Adapter for Update Health packet (ID 0x52).
 * Sent by the server to update the player's health, food, and saturation.
 */
public class JavaUpdateHealthAdpt extends JavaPacketAdapter<JavaUpdateHealthPacket> {

    public JavaUpdateHealthAdpt() {
        super(new JavaUpdateHealthPacket());
    }
    
    @Override
    public void read(DataInputStream in) throws IOException {
        JavaUpdateHealthPacket packet = getCorePacket();
        packet.setHealth(in.readFloat());
        packet.setFood(in.readInt());
        packet.setSaturation(in.readFloat());
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        JavaUpdateHealthPacket packet = getCorePacket();
        out.writeFloat(packet.getHealth());
        out.writeInt(packet.getFood());
        out.writeFloat(packet.getSaturation());
    }
}