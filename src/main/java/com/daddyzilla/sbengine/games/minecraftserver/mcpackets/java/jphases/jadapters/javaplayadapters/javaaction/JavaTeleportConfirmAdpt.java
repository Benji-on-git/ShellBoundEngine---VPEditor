package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaaction;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.action.TeleportConfirmPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

/**
 * Adapter for Teleport Confirm packet (client → server).
 */
public class JavaTeleportConfirmAdpt extends JavaPacketAdapter<TeleportConfirmPacket> {

    public JavaTeleportConfirmAdpt() {
        super(new TeleportConfirmPacket());
    }

    public JavaTeleportConfirmAdpt(int teleportId) {
        super(new TeleportConfirmPacket(teleportId));
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        core.setTeleportId(VarIntUtils.readVarInt(in));
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        VarIntUtils.writeVarInt(out, core.getTeleportId());
    }

    @Override
    public void handle(UUID uuid) {
        System.out.println("[" + getClass().getSimpleName() + "] handle() not yet implemented for " + uuid);
    }
}
