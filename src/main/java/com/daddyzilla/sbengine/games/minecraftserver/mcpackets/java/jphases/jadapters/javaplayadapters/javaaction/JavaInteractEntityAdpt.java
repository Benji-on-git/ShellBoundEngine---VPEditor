package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaaction;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.action.InteractEntityPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

/**
 * Java adapter for Interact Entity packet (Client → Server).
 */
public class JavaInteractEntityAdpt extends JavaPacketAdapter<InteractEntityPacket> {

    public JavaInteractEntityAdpt() {
        super(new InteractEntityPacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        core.setEntityId(VarIntUtils.readVarInt(in));
        // You may expand here to read action type, hand, or position if needed
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        VarIntUtils.writeVarInt(out, core.getEntityId());
        // You may expand here to write action type, hand, or position if needed
    }

        @Override
    public void handle(UUID uuid) {
        System.out.println("[" + getClass().getSimpleName() + "] handle() not yet implemented for " + uuid);
    }

}
