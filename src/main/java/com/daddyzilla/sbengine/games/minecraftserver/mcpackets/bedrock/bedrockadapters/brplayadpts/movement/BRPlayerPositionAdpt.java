package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrockadapters.brplayadpts.movement;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

/**
 * Concrete packet for player position (client → server).
 */
public class BRPlayerPositionAdpt extends BRPlayerMovementAdpt {

    private double x, y, z;

    public BRPlayerPositionAdpt() {}

    public BRPlayerPositionAdpt(double x, double y, double z, boolean onGround) {
        super(onGround);
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public double getX() { return x; }
    public void setX(double x) { this.x = x; }

    public double getY() { return y; }
    public void setY(double y) { this.y = y; }

    public double getZ() { return z; }
    public void setZ(double z) { this.z = z; }

    @Override
    public void read(DataInputStream in) throws IOException {
        this.x = in.readDouble();
        this.y = in.readDouble();
        this.z = in.readDouble();
        this.onGround = in.readBoolean();
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeByte(getPacketId());
        out.writeDouble(x);
        out.writeDouble(y);
        out.writeDouble(z);
        out.writeBoolean(onGround);
    }

    public int getPacketId() {
        return 0x14;
    }

    @Override
    public void handle(UUID playerId) {
        System.out.printf("[BRPlayerPositionAdpt] Movement from %s → X: %.2f, Y: %.2f, Z: %.2f, onGround=%s%n",
                playerId, x, y, z, onGround);
    }
}
