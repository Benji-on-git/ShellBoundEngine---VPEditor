package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaconfigurationadapters;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.configuration.FinishConfigurationPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;

public class JavaFinishConfigurationAdpt extends JavaPacketAdapter<FinishConfigurationPacket> {

    public JavaFinishConfigurationAdpt() {
        super(new FinishConfigurationPacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        // no data to read
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        // no data to write
    }

    @Override
    public void handle(UUID uuid) {
        // handle logic here if needed
    }
}
