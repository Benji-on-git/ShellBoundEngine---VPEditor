package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaaction;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.action.PlayerCommandPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

/**
 * Java adapter for Player Command packet (client → server).
 */
public class JavaPlayerCommandAdpt extends JavaPacketAdapter<PlayerCommandPacket> {

    public JavaPlayerCommandAdpt() {
        super(new PlayerCommandPacket());
    }

    public JavaPlayerCommandAdpt(String entityId, String command) {
        super(new PlayerCommandPacket(entityId, command));
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        int entityIdLength = VarIntUtils.readVarInt(in);
        byte[] entityIdBytes = in.readNBytes(entityIdLength);
        core.setEntityId(new String(entityIdBytes, StandardCharsets.UTF_8));

        int commandLength = VarIntUtils.readVarInt(in);
        byte[] commandBytes = in.readNBytes(commandLength);
        core.setCommand(new String(commandBytes, StandardCharsets.UTF_8));
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        byte[] entityIdBytes = core.getEntityId().getBytes(StandardCharsets.UTF_8);
        VarIntUtils.writeVarInt(out, entityIdBytes.length);
        out.write(entityIdBytes);

        byte[] commandBytes = core.getCommand().getBytes(StandardCharsets.UTF_8);
        VarIntUtils.writeVarInt(out, commandBytes.length);
        out.write(commandBytes);
    }

    @Override
    public void handle(UUID playerId) {
        System.out.printf("[JavaPlayerCommandAdpt] %s issued command '%s' targeting entity %s%n",
                playerId, core.getCommand(), core.getEntityId());
    }
}
