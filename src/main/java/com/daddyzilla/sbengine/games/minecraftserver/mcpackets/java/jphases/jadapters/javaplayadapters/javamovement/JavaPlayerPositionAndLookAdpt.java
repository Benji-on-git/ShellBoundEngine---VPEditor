package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javamovement;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.movement.PlayerPositionAndLookPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

/**
 * Adapter for PlayerPositionAndLook packet (server → client).
 * Teleports player and sets look direction with a teleport ID.
 */
public class JavaPlayerPositionAndLookAdpt extends JavaPacketAdapter<PlayerPositionAndLookPacket> {

    private int teleportId = 1; // Will be set per player session

    public JavaPlayerPositionAndLookAdpt() {
        super(new PlayerPositionAndLookPacket());
    }

    // Added constructor accepting core packet instance
    public JavaPlayerPositionAndLookAdpt(PlayerPositionAndLookPacket core) {
        super(core);
    }

    public JavaPlayerPositionAndLookAdpt(double x, double y, double z, float yaw, float pitch, int teleportId) {
        super(new PlayerPositionAndLookPacket(x, y, z, yaw, pitch));
        this.teleportId = teleportId;
    }

    public void setTeleportId(int teleportId) {
        this.teleportId = teleportId;
    }

    public int getTeleportId() {
        return teleportId;
    }

    @Override
    public void read(DataInputStream in) {
        // Server → Client only, not read
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeDouble(core.getX());           // Position X
        out.writeDouble(core.getY());           // Position Y
        out.writeDouble(core.getZ());           // Position Z
        out.writeFloat(core.getYaw());          // Yaw
        out.writeFloat(core.getPitch());        // Pitch
        out.writeByte(0x00);                    // Flags (0x00 = absolute positioning)
        VarIntUtils.writeVarInt(out, teleportId); // Teleport confirmation ID
    }

    @Override
    public PlayerPositionAndLookPacket getCorePacket() {
        return core;
    }

    @Override
    public void handle(UUID uuid) {
        System.out.println("[" + getClass().getSimpleName() + "] handle() not used for server→client packet: " + uuid);
    }
}
