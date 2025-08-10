package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaaction;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.action.UseEntityPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;

/**
 * Java adapter for UseEntityPacket (client → server).
 */
public class JavaUseEntityAdpt extends JavaPacketAdapter<UseEntityPacket> {

    public JavaUseEntityAdpt() {
        super(new UseEntityPacket());
    }

    public JavaUseEntityAdpt(int entityId, int actionType, float targetX, float targetY, float targetZ, boolean sneaking) {
        super(new UseEntityPacket(entityId, actionType, targetX, targetY, targetZ, sneaking));
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        core.setEntityId(in.readInt());
        core.setActionType(in.readByte());
        core.setTargetX(in.readFloat());
        core.setTargetY(in.readFloat());
        core.setTargetZ(in.readFloat());
        core.setSneaking(in.readBoolean());
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeInt(core.getEntityId());
        out.writeByte(core.getActionType());
        out.writeFloat(core.getTargetX());
        out.writeFloat(core.getTargetY());
        out.writeFloat(core.getTargetZ());
        out.writeBoolean(core.isSneaking());
    }

    @Override
    public void handle(UUID playerId) {
        System.out.printf("[JavaUseEntityAdpt] Player %s used action %d on entity %d at (%.2f, %.2f, %.2f), sneaking: %b%n",
                playerId, core.getActionType(), core.getEntityId(),
                core.getTargetX(), core.getTargetY(), core.getTargetZ(),
                core.isSneaking());
    }
}
