package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jsniff.javasnifftypes;

import java.io.File;
import java.util.List;

public class JavaSniffedPacketVersion {

    private final int protocolId;
    private final String mcVersion;
    private final File jarReference;
    private final List<JavaSniffedPacket> packets;

    public JavaSniffedPacketVersion(int protocolId, String mcVersion, File jarReference, List<JavaSniffedPacket> packets) {
        this.protocolId = protocolId;
        this.mcVersion = mcVersion;
        this.jarReference = jarReference;
        this.packets = packets;
    }

    public int getProtocolId() { return protocolId; }
    public String getMcVersion() { return mcVersion; }
    public File getJarReference() { return jarReference; }
    public List<JavaSniffedPacket> getPackets() { return packets; }
}
