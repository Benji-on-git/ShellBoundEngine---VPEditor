package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javahandshakeadapters;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javahandshakepackets.JavaHandshakePacket;
import com.daddyzilla.sbengine.sbcore.sbnetwork.networkprotocol.SBProtocolState;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * Java adapter for the handshake packet (C → S).
 */
public class JavaHandshakeAdpt extends JavaPacketAdapter<JavaHandshakePacket> {

    public JavaHandshakeAdpt() {
        super(new JavaHandshakePacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        int protocolVersion = VarIntUtils.readVarInt(in);
        String serverAddress = readString(in);
        int serverPort = in.readUnsignedShort();
        int state = VarIntUtils.readVarInt(in);

        SBProtocolState nextState = switch (state) {
            case 1 -> SBProtocolState.STATUS;
            case 2 -> SBProtocolState.LOGIN;
            default -> SBProtocolState.DISCONNECTED;
        };

        core.setProtocolVersion(protocolVersion);
        core.setServerAddress(serverAddress);
        core.setServerPort(serverPort);
        core.setNextState(nextState);
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        VarIntUtils.writeVarInt(out, core.getProtocolVersion());
        writeString(out, core.getServerAddress());
        out.writeShort(core.getServerPort());
        VarIntUtils.writeVarInt(out, switch (core.getNextState()) {
            case STATUS -> 1;
            case LOGIN -> 2;
            default -> -1;
        });
    }

    private String readString(DataInputStream in) throws IOException {
        int len = VarIntUtils.readVarInt(in);
        byte[] bytes = new byte[len];
        in.readFully(bytes);
        return new String(bytes, StandardCharsets.UTF_8);
    }

    private void writeString(DataOutputStream out, String str) throws IOException {
        byte[] bytes = str.getBytes(StandardCharsets.UTF_8);
        VarIntUtils.writeVarInt(out, bytes.length);
        out.write(bytes);
    }
    @Override
    public void handle(UUID uuid) {
        System.out.println("[" + getClass().getSimpleName() + "] handle() not yet implemented for " + uuid);
    }

}
