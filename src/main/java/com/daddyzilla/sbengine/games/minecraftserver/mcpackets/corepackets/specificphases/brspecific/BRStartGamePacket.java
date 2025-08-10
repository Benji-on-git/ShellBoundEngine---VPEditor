package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.specificphases.brspecific;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public class BRStartGamePacket {

    private long entityId = 1;
    private float x = 0, y = 100, z = 0;
    private float pitch = 0, yaw = 0;
    private int gamemode = 1; // Survival
    private String levelName = "Flat World";

    // Unified method to be called by adapters
    public void write(DataOutputStream out) throws IOException {
        encode(out);
    }

    // Internal encoder used by the network layer
    public void encode(DataOutputStream out) throws IOException {
        out.writeByte(0x0B); // Packet ID for StartGame
        out.writeLong(entityId);
        out.writeLong(entityId); // runtime ID
        out.writeInt(gamemode);
        out.writeFloat(x);
        out.writeFloat(y);
        out.writeFloat(z);
        out.writeFloat(yaw);
        out.writeFloat(pitch);
        out.writeInt(gamemode); // Player gamemode again
        out.writeInt(0); // Spawn biome override
        out.writeBoolean(false); // Custom biome override
        out.writeBoolean(false); // Permissions level
        out.writeInt(0); // World seed
        out.writeShort(0); // Dimension ID
        out.writeInt(0); // Generator ID
        out.writeBoolean(false); // World is flat
        out.writeByte(0); // Difficulty
        out.writeBoolean(true); // Spawn settings enabled
        out.writeBoolean(false); // Achievements disabled
        out.writeUTF(levelName); // Level name
        // Skipping dozens of other bytes for simplicity in minimal launch
    }

    public void decode(DataInputStream in) throws IOException {
        throw new UnsupportedOperationException("StartGamePacket is serverbound only.");
    }

    public void setSpawn(float x, float y, float z, float yaw, float pitch) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
    }

    public void setLevelName(String name) {
        this.levelName = name;
    }

    // ✅ Added Getters
    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public float getZ() {
        return z;
    }

    public String getDimension() {
        return "overworld"; // Static for now; make dynamic if dimension logic is added
    }
}
