package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaaction;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.action.PlayerActionOnBlockPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;

/**
 * Java adapter for PlayerActionOnBlockPacket (client → server).
 */
public class JavaPlayerActionOnBlockAdpt extends JavaPacketAdapter<PlayerActionOnBlockPacket> {

    public JavaPlayerActionOnBlockAdpt() {
        super(new PlayerActionOnBlockPacket());
    }

    public JavaPlayerActionOnBlockAdpt(int actionId, int face, int x, int y, int z) {
        super(new PlayerActionOnBlockPacket(actionId, face, x, y, z));
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        core.setActionId(in.readByte());
        core.setX(in.readInt());
        core.setY(in.readInt());
        core.setZ(in.readInt());
        core.setFace(in.readByte());
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeByte(core.getActionId());
        out.writeInt(core.getX());
        out.writeInt(core.getY());
        out.writeInt(core.getZ());
        out.writeByte(core.getFace());
    }

    @Override
    public void handle(UUID playerId) {
        System.out.printf("[%s] Player %s performed action %d on block (%d, %d, %d) face %d%n",
                getClass().getSimpleName(),
                playerId,
                core.getActionId(),
                core.getX(),
                core.getY(),
                core.getZ(),
                core.getFace());
    }
}
