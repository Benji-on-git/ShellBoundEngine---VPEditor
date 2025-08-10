package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

/**
 * Abstract base class for Java packet adapters.
 * Wraps a data-only packet and contains all logic.
 *
 * @param <T> the type of data-only packet
 */
public abstract class JavaPacketAdapter<T extends JavaPacket> {

    protected T core;

    public JavaPacketAdapter(T core) {
        this.core = core;
    }

    public T getCorePacket() {
        return core;
    }

    public void setCorePacket(T core) {
        this.core = core;
    }

    public abstract void read(DataInputStream in) throws IOException;

    public abstract void write(DataOutputStream out) throws IOException;

    public void handle(UUID uuid) {
        // Optional runtime logic; override if needed
    }
}
