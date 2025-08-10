package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javahandshakepackets;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;
import com.daddyzilla.sbengine.sbcore.sbnetwork.networkprotocol.SBProtocolState;

public class JavaHandshakePacket implements JavaPacket {

    private int protocolVersion;
    private String serverAddress;
    private int serverPort;
    private SBProtocolState nextState;

    public JavaHandshakePacket() {}

    // Getters and setters
    public int getProtocolVersion() { return protocolVersion; }
    public void setProtocolVersion(int protocolVersion) { this.protocolVersion = protocolVersion; }

    public String getServerAddress() { return serverAddress; }
    public void setServerAddress(String serverAddress) { this.serverAddress = serverAddress; }

    public int getServerPort() { return serverPort; }
    public void setServerPort(int serverPort) { this.serverPort = serverPort; }

    public SBProtocolState getNextState() { return nextState; }
    public void setNextState(SBProtocolState nextState) { this.nextState = nextState; }
}
