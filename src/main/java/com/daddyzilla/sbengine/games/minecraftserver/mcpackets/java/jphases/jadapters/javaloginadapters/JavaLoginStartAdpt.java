package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaloginadapters;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javaloginpackets.JavaLoginStartPacket;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * Java adapter for Login Start packet (Client → Server).
 */
public class JavaLoginStartAdpt extends JavaPacketAdapter<JavaLoginStartPacket> {

    public JavaLoginStartAdpt() {
        super(new JavaLoginStartPacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        int length = VarIntUtils.readVarInt(in);
        byte[] bytes = new byte[length];
        in.readFully(bytes);
        core.setUsername(new String(bytes, StandardCharsets.UTF_8));
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        byte[] bytes = core.getUsername().getBytes(StandardCharsets.UTF_8);
        VarIntUtils.writeVarInt(out, bytes.length);
        out.write(bytes);
    }

        @Override
    public void handle(UUID uuid) {
        System.out.println("[" + getClass().getSimpleName() + "] handle() not yet implemented for " + uuid);
    }

}
