package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javaplaypackets.javaplayerpackets;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.action.PlayerActionPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

public class JavaPlayerActionAdpt extends JavaPacketAdapter<PlayerActionPacket> {

    public JavaPlayerActionAdpt() {
        super(new PlayerActionPacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        getCorePacket().setEntityId(VarIntUtils.readVarInt(in));
        getCorePacket().setActionId(VarIntUtils.readVarInt(in));
        getCorePacket().setJumpBoost(VarIntUtils.readVarInt(in));
        getCorePacket().setPositionX(in.readInt());
        getCorePacket().setPositionY(in.readInt());
        getCorePacket().setPositionZ(in.readInt());
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        VarIntUtils.writeVarInt(out, getCorePacket().getEntityId());
        VarIntUtils.writeVarInt(out, getCorePacket().getActionId());
        VarIntUtils.writeVarInt(out, getCorePacket().getJumpBoost());
        out.writeInt(getCorePacket().getPositionX());
        out.writeInt(getCorePacket().getPositionY());
        out.writeInt(getCorePacket().getPositionZ());
    }

    @Override
    public void handle(UUID playerId) {
        System.out.printf("[JavaPlayerActionAdpt] Player %s performed action %d on entity %d with jump=%d at (%d, %d, %d)%n",
                playerId,
                getCorePacket().getActionId(),
                getCorePacket().getEntityId(),
                getCorePacket().getJumpBoost(),
                getCorePacket().getPositionX(),
                getCorePacket().getPositionY(),
                getCorePacket().getPositionZ());
    }
}
