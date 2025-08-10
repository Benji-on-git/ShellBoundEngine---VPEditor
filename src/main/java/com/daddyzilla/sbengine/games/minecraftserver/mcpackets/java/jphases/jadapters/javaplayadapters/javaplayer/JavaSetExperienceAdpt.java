package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaplayer;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.player.SetExperiencePacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;

/**
 * Java adapter for SetExperiencePacket (server → client).
 */
public class JavaSetExperienceAdpt extends JavaPacketAdapter<SetExperiencePacket> {

    public JavaSetExperienceAdpt() {
        super(new SetExperiencePacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        core.setExperienceBar(in.readFloat());
        core.setLevel(in.readInt());
        core.setTotalExperience(in.readInt());
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeFloat(core.getExperienceBar());
        out.writeInt(core.getLevel());
        out.writeInt(core.getTotalExperience());
    }

    @Override
    public void handle(UUID playerId) {
        System.out.printf("[JavaSetExperienceAdpt] Experience updated: bar=%.2f, level=%d, total=%d for player %s%n",
                core.getExperienceBar(), core.getLevel(), core.getTotalExperience(), playerId);
    }
}
