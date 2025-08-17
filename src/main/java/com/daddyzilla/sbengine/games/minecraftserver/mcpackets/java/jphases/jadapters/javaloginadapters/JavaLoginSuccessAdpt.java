package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaloginadapters;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.login.CommonLoginSuccessPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

/**
 * Java adapter for Login Success packet (Server → Client).
 */
public class JavaLoginSuccessAdpt extends JavaPacketAdapter<CommonLoginSuccessPacket> {

    public JavaLoginSuccessAdpt() {
        super(new CommonLoginSuccessPacket());
    }

    // Constructor accepting an existing core packet instance
    public JavaLoginSuccessAdpt(CommonLoginSuccessPacket core) {
        super(core);
    }

    @Override
    public void read(DataInputStream in) {
        // Not needed (Server → Client only)
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        writeString(out, core.getUuid());
        writeString(out, core.getUsername());
        System.out.println("[JavaLoginSuccessAdpt] Sent LoginSuccess packet to client [" + core.getUsername() + ", UUID=" + core.getUuid() + "]");
    }

    private void writeString(DataOutputStream out, String str) throws IOException {
        byte[] bytes = str.getBytes("UTF-8");
        VarIntUtils.writeVarInt(out, bytes.length);
        out.write(bytes);
    }

    @Override
    public void handle(UUID uuid) {
        System.out.println("[JavaLoginSuccessAdpt] handle() not yet implemented for " + uuid);
        // Additional handling logic can be implemented here if needed
    }
}
