package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaplayer;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.action.PlayerAbilitiesPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;

/**
 * Java adapter for Player Abilities packet (Server → Client).
 * Contains player status flags (e.g. invulnerability, flying).
 */
public class JavaPlayerAbilitiesAdpt extends JavaPacketAdapter<PlayerAbilitiesPacket> {

    public JavaPlayerAbilitiesAdpt() {
        super(new PlayerAbilitiesPacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        core.setFlags(in.readByte());
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeByte(core.getFlags());
    }

        @Override
    public void handle(UUID uuid) {
        System.out.println("[" + getClass().getSimpleName() + "] handle() not yet implemented for " + uuid);
    }
}
