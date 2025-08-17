package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaloginadapters;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javaloginpackets.JavaJoinGamePacket;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * Java adapter for Join Game packet (Server → Client).
 */
public class JavaJoinGameAdpt extends JavaPacketAdapter<JavaJoinGamePacket> {

    public JavaJoinGameAdpt() {
        super(new JavaJoinGamePacket(1));
    }

    // Constructor to accept existing core packet instance
    public JavaJoinGameAdpt(JavaJoinGamePacket core) {
        super(core);
    }

    @Override
    public void read(DataInputStream in) {
        // Server to client only – no need to read
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        System.out.println("→ Sending JoinGame");

        out.writeInt(core.getEntityId());   // Entity ID
        out.writeBoolean(false);            // Hardcore
        out.writeByte(0);                   // Gamemode
        out.writeByte(-1);                  // Previous Gamemode

        VarIntUtils.writeVarInt(out, 1);    // Dimension count
        writeString(out, "minecraft:overworld");

        writeString(out, "minecraft:overworld"); // Dimension type
        writeString(out, "minecraft:overworld"); // Dimension name

        out.writeLong(0L);                  // Hashed seed
        VarIntUtils.writeVarInt(out, 10);   // Max players (ignored)
        VarIntUtils.writeVarInt(out, 16);   // View distance
        VarIntUtils.writeVarInt(out, 16);   // Simulation distance

        out.writeBoolean(false);            // Reduced debug info
        out.writeBoolean(true);             // Enable respawn screen
        out.writeBoolean(false);            // Do limited crafting
        out.writeBoolean(false);            // Debug mode
    }

    private void writeString(DataOutputStream out, String str) throws IOException {
        byte[] bytes = str.getBytes(StandardCharsets.UTF_8);
        VarIntUtils.writeVarInt(out, bytes.length);
        out.write(bytes);
    }

    @Override
    public void handle(UUID uuid) {
        System.out.println("[" + getClass().getSimpleName() + "] Sent JoinGame packet to " + uuid);

        // Additional logic when handling this packet can be added here
    }
}
