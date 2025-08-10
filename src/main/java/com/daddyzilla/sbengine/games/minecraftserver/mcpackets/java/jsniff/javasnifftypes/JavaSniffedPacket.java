package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jsniff.javasnifftypes;

public class JavaSniffedPacket {

    private final int packetId;
    private final String name;
    private final String phase;

    public JavaSniffedPacket(int packetId, String name, String phase) {
        this.packetId = packetId;
        this.name = name;
        this.phase = phase;
    }

    public int getPacketId() { return packetId; }
    public String getName() { return name; }
    public String getPhase() { return phase; }
}
