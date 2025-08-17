package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javastatusadapters;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javastatuspackets.JavaClientStatusPacket;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public class JavaClientStatusAdpt extends JavaPacketAdapter<JavaClientStatusPacket> {

    public JavaClientStatusAdpt() {
        super(null);
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        int actionId = VarIntUtils.readVarInt(in);
        setCorePacket(new JavaClientStatusPacket(actionId));
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        VarIntUtils.writeVarInt(out, getCorePacket().getActionId());
    }
}
