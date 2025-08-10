package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaanim;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.anim.AnimationPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;

/**
 * Java adapter for the Animation packet (Client → Server).
 */
public class JavaAnimationAdpt extends JavaPacketAdapter<AnimationPacket> {

    public JavaAnimationAdpt() {
        super(new AnimationPacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        core.setHand(in.readByte());
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeByte(core.getHand());
    }
    
        @Override
    public void handle(UUID uuid) {
        System.out.println("[" + getClass().getSimpleName() + "] handle() not yet implemented for " + uuid);
    }
}
