package com.daddyzilla.sbengine.sbcore.sbnetwork.networkprotocol;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork.BedrockNetworkManagerImpl;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksniffregistry.BedrockSniffedPacketRegistry;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksniffregistry.BedrockSniffedPhaseRegistry;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksniffregistry.BedrockSniffedVersionRegistry;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksnifftypes.BedrockSniffedPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.javaregistry.JavaPacketRegistry;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jnetwork.JavaNetworkManagerImpl;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaaction.JavaChatCommandAdpt;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.*;
import java.util.UUID;

public class SBCentralPacketDispatch {

    private static SBCentralPacketDispatch instance;

    public static void init(JavaNetworkManagerImpl javaManager,
                            BedrockNetworkManagerImpl bedrockManager,
                            JavaPacketRegistry javaRegistry,
                            BedrockSniffedPacketRegistry sniffedPacketRegistry,
                            BedrockSniffedPhaseRegistry sniffedPhaseRegistry,
                            BedrockSniffedVersionRegistry sniffedVersionRegistry) {
        if (instance == null) {
            instance = new SBCentralPacketDispatch(javaManager, bedrockManager, javaRegistry,
                    sniffedPacketRegistry, sniffedPhaseRegistry, sniffedVersionRegistry);
        }
    }

    public static SBCentralPacketDispatch getInstance() {
        if (instance == null) {
            throw new IllegalStateException("SBCentralPacketDispatch has not been initialized.");
        }
        return instance;
    }

    private final JavaNetworkManagerImpl javaManager;
    private final BedrockNetworkManagerImpl bedrockManager;
    private final JavaPacketRegistry javaRegistry;

    @SuppressWarnings("unused")
    private final BedrockSniffedPacketRegistry sniffedPacketRegistry;
    @SuppressWarnings("unused")
    private final BedrockSniffedPhaseRegistry sniffedPhaseRegistry;
    @SuppressWarnings("unused")
    private final BedrockSniffedVersionRegistry sniffedVersionRegistry;

    public SBCentralPacketDispatch(JavaNetworkManagerImpl javaManager,
                                   BedrockNetworkManagerImpl bedrockManager,
                                   JavaPacketRegistry javaRegistry,
                                   BedrockSniffedPacketRegistry sniffedPacketRegistry,
                                   BedrockSniffedPhaseRegistry sniffedPhaseRegistry,
                                   BedrockSniffedVersionRegistry sniffedVersionRegistry) {
        this.javaManager = javaManager;
        this.bedrockManager = bedrockManager;
        this.javaRegistry = javaRegistry;

        this.sniffedPacketRegistry = sniffedPacketRegistry;
        this.sniffedPhaseRegistry = sniffedPhaseRegistry;
        this.sniffedVersionRegistry = sniffedVersionRegistry;
    }

    public void dispatch(int protocolVersion, SBProtocolState state, SBConnection connection, Object packet) {
        if (packet instanceof JavaPacketAdapter<?> javaPacketAdapter) {
            try {
                javaPacketAdapter.handle(connection.getPlayerId());
            } catch (Exception e) {
                System.err.println("[Dispatch] Error handling JavaPacket: " + javaPacketAdapter.getClass().getSimpleName());
                e.printStackTrace();
            }

        } else if (packet instanceof BedrockSniffedPacket sniffedPacket) {
            try {
                // Use sniffedPacketRegistry for additional logic or validation
                if (!BedrockSniffedPacketRegistry.getInstance().contains(sniffedPacket.getPacketId())) {
                    System.err.println("[Dispatch] Unknown sniffed packet ID: " + sniffedPacket.getPacketId());
                }
                sniffedPacket.toBytes(); // Optional serialization
                // You can add custom handling here if needed
            } catch (IOException e) {
                System.err.println("[Dispatch] Failed to serialize BedrockSniffedPacket for " + connection.getPlayerId());
                e.printStackTrace();
            }

        } else {
            System.err.println("[Dispatch] Unsupported packet type: " + packet.getClass().getName());
        }
    }

    public void handleJavaPacket(UUID uuid, byte[] rawData) {
        try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(rawData))) {
            int packetId = VarIntUtils.readVarInt(in);
            int remaining = rawData.length - VarIntUtils.getVarIntLength(packetId);
            byte[] payload = new byte[remaining];
            in.readFully(payload);
            routeJavaPacket(uuid, packetId, payload);
        } catch (IOException e) {
            System.err.println("[SBCentralPacketDispatch] Failed to parse Java packet from " + uuid + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void routeJavaPacket(UUID uuid, int packetId, byte[] payload) {
        SBProtocolState state = javaManager.getProtocolState(uuid);
        try {
            JavaPacketRegistry.Phase phase = JavaPacketRegistry.Phase.valueOf(state.name());
            JavaPacketAdapter<?> adapter = javaRegistry.createAdapter(phase, packetId, JavaPacketRegistry.Direction.SERVERBOUND);
            if (adapter == null) return;

            try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(payload))) {
                adapter.read(in);
                if (adapter instanceof JavaChatCommandAdpt cmdAdpt) {
                    System.out.println("[ChatCommand] Player issued command: " + cmdAdpt.getCorePacket().getCommand());
                }
                adapter.handle(uuid);
            }

        } catch (Exception e) {
            System.err.println("[SBCentralPacketDispatch] Failed to handle Java packet: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void handleBedrockPacket(UUID uuid, byte[] rawData) {
        try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(rawData))) {
            int packetId = in.readUnsignedByte();
            int remaining = rawData.length - 1;
            byte[] payload = new byte[remaining];
            in.readFully(payload);
            routeBedrockPacket(uuid, packetId, payload);
        } catch (IOException e) {
            System.err.println("[SBCentralPacketDispatch] Failed to parse Bedrock packet from " + uuid + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void routeBedrockPacket(UUID uuid, int packetId, byte[] payload) {
        SBProtocolState state = bedrockManager.getProtocolState(uuid);
        try {
            BedrockSniffedPacket sniffedPacket =BedrockSniffedPacketRegistry.getInstance().get(packetId);;
            if (sniffedPacket == null) {
                System.err.println("[SBCentralPacketDispatch] No sniffed packet found for ID: " + packetId);
                return;
            }
            // TODO: Deserialize payload into sniffedPacket fields if required

            dispatch(state.ordinal(), state, bedrockManager.getConnection(uuid), sniffedPacket);
        } catch (Exception e) {
            System.err.println("[SBCentralPacketDispatch] Failed to handle Bedrock packet: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void sendPacket(UUID playerId, Object adapter) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(baos);

            if (adapter instanceof JavaPacketAdapter<?> javaAdapter) {
                int packetId = javaRegistry.getPacketId(javaAdapter);
                VarIntUtils.writeVarInt(out, packetId);
                javaAdapter.write(out);
                out.flush();
                javaManager.sendPacket(playerId, baos.toByteArray());

            } else if (adapter instanceof BedrockSniffedPacket sniffedPacket) {
                if (!BedrockSniffedPacketRegistry.getInstance().contains(sniffedPacket.getPacketId())) {
                    System.err.println("[SBCentralPacketDispatch] Attempt to send unknown sniffed packet: " + sniffedPacket.getPacketId());
                    return;
                }
                byte[] bytes = sniffedPacket.toBytes();
                bedrockManager.sendPacket(playerId, bytes);

            } else {
                System.err.println("[SBCentralPacketDispatch] Unsupported packet type for sendPacket: " + adapter.getClass().getName());
            }

        } catch (IOException e) {
            System.err.println("[SBCentralPacketDispatch] Failed to send packet to " + playerId + ": " + e.getMessage());
            e.printStackTrace();
        }
    }
}
