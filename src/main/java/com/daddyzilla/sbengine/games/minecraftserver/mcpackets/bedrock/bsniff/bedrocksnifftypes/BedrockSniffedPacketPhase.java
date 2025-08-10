package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksnifftypes;

public class BedrockSniffedPacketPhase {
    private final String name;

    public BedrockSniffedPacketPhase(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return "BedrockSniffedPacketPhase{" +
                "name='" + name + '\'' +
                '}';
    }
}
