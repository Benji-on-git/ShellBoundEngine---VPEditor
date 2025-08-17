package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaloginadapters;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javaloginpackets.JavaSetCompressionPacket;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public class JavaSetCompressionAdpt extends JavaPacketAdapter<JavaSetCompressionPacket> {

    public JavaSetCompressionAdpt() {
        super(null);
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        int threshold = VarIntUtils.readVarInt(in);
        this.core = new JavaSetCompressionPacket(threshold);
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        VarIntUtils.writeVarInt(out, core.getThreshold());
    }
}