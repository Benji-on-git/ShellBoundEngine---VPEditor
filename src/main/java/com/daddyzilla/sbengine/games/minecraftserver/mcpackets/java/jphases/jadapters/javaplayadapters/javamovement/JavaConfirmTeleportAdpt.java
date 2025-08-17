package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javamovement;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.movement.ConfirmTeleportPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

/**
 * Java adapter for ConfirmTeleportPacket (client → server).
 * Packet ID 0x00
 */
public class JavaConfirmTeleportAdpt extends JavaPacketAdapter<ConfirmTeleportPacket> {

    public JavaConfirmTeleportAdpt() {
        super(new ConfirmTeleportPacket());
    }
    
    // Added constructor accepting core packet
    public JavaConfirmTeleportAdpt(ConfirmTeleportPacket core) {
        super(core);
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        getCorePacket().setTeleportId(VarIntUtils.readVarInt(in));
    }

    @Override
    public void write(DataOutputStream out) {
        // This packet is clientbound only; we do not send it.
    }

    @Override
    public void handle(UUID connectionId) {
        int teleportId = getCorePacket().getTeleportId();
        System.out.println("[ConfirmTeleport] Received confirmation for teleport ID: " + teleportId + " from " + connectionId);
    }
}
