package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaaction;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.action.HeldItemChangePacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;

/**
 * Java adapter for Held Item Change packet (Client → Server).
 */
public class JavaHeldItemChangeAdpt extends JavaPacketAdapter<HeldItemChangePacket> {

    public JavaHeldItemChangeAdpt() {
        super(new HeldItemChangePacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        core.setSlot(in.readByte());
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeByte(core.getSlot());
    }

        @Override
    public void handle(UUID uuid) {
        System.out.println("[" + getClass().getSimpleName() + "] handle() not yet implemented for " + uuid);
    }

}
