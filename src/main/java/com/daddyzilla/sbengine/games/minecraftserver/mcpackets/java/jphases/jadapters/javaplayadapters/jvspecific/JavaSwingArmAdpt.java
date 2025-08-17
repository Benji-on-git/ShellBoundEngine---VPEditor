package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.jvspecific;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javaplaypackets.jvspecificpackets.JavaSwingArmPacket;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/**
 * Adapter for Swing Arm packet (ID: 0x10, serverbound)
 */
public class JavaSwingArmAdpt extends JavaPacketAdapter<JavaSwingArmPacket> {

    public JavaSwingArmAdpt() {
        super(new JavaSwingArmPacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        int hand = VarIntUtils.readVarInt(in);
        getCorePacket().setHand(hand);
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        VarIntUtils.writeVarInt(out, getCorePacket().getHand());
    }
}
