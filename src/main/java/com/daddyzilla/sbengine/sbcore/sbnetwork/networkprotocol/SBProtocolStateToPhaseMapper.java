package com.daddyzilla.sbengine.sbcore.sbnetwork.networkprotocol;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksnifftypes.BedrockSniffedPacketPhase;

/**
 * Maps SBProtocolState to BedrockSniffedPacketPhase.
 */
public class SBProtocolStateToPhaseMapper {

    public static BedrockSniffedPacketPhase toBedrockPhase(SBProtocolState state) {
        if (state == null) throw new IllegalArgumentException("SBProtocolState cannot be null");

        return switch (state) {
            case HANDSHAKE -> new BedrockSniffedPacketPhase("handshake");
            case LOGIN -> new BedrockSniffedPacketPhase("login");
            case JOIN -> new BedrockSniffedPacketPhase("join");
            case PLAY -> new BedrockSniffedPacketPhase("play");
            case STATUS -> new BedrockSniffedPacketPhase("status");
            case DISCONNECTED -> new BedrockSniffedPacketPhase("disconnected");
        };
    }

    public static String toBedrockPhaseName(SBProtocolState state) {
        if (state == null) throw new IllegalArgumentException("SBProtocolState cannot be null");

        return switch (state) {
            case HANDSHAKE -> "handshake";
            case LOGIN -> "login";
            case JOIN -> "join";
            case PLAY -> "play";
            case STATUS -> "status";
            case DISCONNECTED -> "disconnected";
        };
    }
}
