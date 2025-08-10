package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javamovement;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.movement.PlayerPosLookPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;

/**
 * Adapter for Player Position + Look packet (client → server).
 */
public class JavaPlayerPosLookAdpt extends JavaPacketAdapter<PlayerPosLookPacket> {

    public JavaPlayerPosLookAdpt() {
        super(new PlayerPosLookPacket());
    }

    public JavaPlayerPosLookAdpt(double x, double y, double z, float yaw, float pitch, boolean onGround) {
        super(new PlayerPosLookPacket(x, y, z, yaw, pitch, onGround));
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        core.setX(in.readDouble());
        core.setY(in.readDouble());
        core.setZ(in.readDouble());
        core.setYaw(in.readFloat());
        core.setPitch(in.readFloat());
        core.setOnGround(in.readBoolean());
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeDouble(core.getX());
        out.writeDouble(core.getY());
        out.writeDouble(core.getZ());
        out.writeFloat(core.getYaw());
        out.writeFloat(core.getPitch());
        out.writeBoolean(core.isOnGround());
    }

        @Override
    public void handle(UUID uuid) {
        System.out.println("[" + getClass().getSimpleName() + "] handle() not yet implemented for " + uuid);
    }

}
