package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaaction;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.action.UseItemPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

/**
 * Java adapter for Use Item packet (client → server).
 */
public class JavaUseItemAdpt extends JavaPacketAdapter<UseItemPacket> {

    public JavaUseItemAdpt() {
        super(new UseItemPacket());
    }

    public JavaUseItemAdpt(int hand) {
        super(new UseItemPacket(hand));
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        core.setHand(VarIntUtils.readVarInt(in));
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeByte(core.getHand()); // Hand value fits in a byte
    }

    @Override
    public void handle(UUID uuid) {
        System.out.println("[" + getClass().getSimpleName() + "] handle() not yet implemented for " + uuid);
    }
}
