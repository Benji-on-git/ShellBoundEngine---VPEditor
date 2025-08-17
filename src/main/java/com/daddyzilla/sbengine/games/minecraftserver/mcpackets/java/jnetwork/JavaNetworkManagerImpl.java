package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jnetwork;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.world.CommonChunkManager;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.javaregistry.JavaPacketRegistry;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaloginadapters.JavaJoinGameAdpt;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javamovement.JavaPlayerPositionAndLookAdpt;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaworld.JavaChunkDataAdpt;
import com.daddyzilla.sbengine.sbcore.sbnetwork.networkprotocol.SBNetworkManager;
import com.daddyzilla.sbengine.sbcore.sbnetwork.networkprotocol.SBPlayerSession;
import com.daddyzilla.sbengine.sbcore.sbnetwork.networkprotocol.SBPlayerSessionManager;
import com.daddyzilla.sbengine.sbcore.sbnetwork.networkprotocol.SBProtocolState;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;

public class JavaNetworkManagerImpl implements JavaNetworkManager, SBNetworkManager {

    private static final JavaNetworkManagerImpl instance = new JavaNetworkManagerImpl();

    private BiConsumer<UUID, byte[]> packetHandler;
    private final Map<UUID, SBProtocolState> protocolStates = new ConcurrentHashMap<>();
    private final Map<UUID, JavaClientConnection> connections = new ConcurrentHashMap<>();
    private CommonChunkManager chunkManager;

    private JavaNetworkManagerImpl() {}

    public static JavaNetworkManagerImpl getInstance() {
        return instance;
    }

    public JavaClientConnection getConnection(UUID uuid) {
        System.out.println("[JavaNetworkManagerImpl] Fetching connection for player: " + uuid);
        return connections.get(uuid);
    }

    public void registerConnection(JavaClientConnection conn) {
        UUID id = conn.getPlayerId();
        connections.put(id, conn);
        System.out.println("[JavaNetworkManagerImpl] Registered connection for player: " + id);
        setProtocolState(id, SBProtocolState.PLAY);
    }

    public void removeConnection(UUID uuid) {
        connections.remove(uuid);
        System.out.println("[JavaNetworkManagerImpl] Removed connection for: " + uuid);
        removeProtocolState(uuid);
    }

    public void setChunkManager(CommonChunkManager chunkManager) {
        this.chunkManager = chunkManager;
        JavaChunkDataAdpt.setChunkManager(chunkManager);
        System.out.println("[JavaNetworkManagerImpl] Chunk manager set: " + chunkManager.getClass().getSimpleName());
    }

    public CommonChunkManager getCommonChunkManager() {
        return chunkManager;
    }

    public Collection<JavaClientConnection> getAllConnections() {
        return connections.values();
    }

    @Override
    public void readPacket(JavaClientConnection conn, DataInputStream in) {
        UUID uuid = conn.getPlayerId();
        try {
            int length = VarIntUtils.readVarInt(in);
            byte[] raw = new byte[length];
            in.readFully(raw);
            System.out.printf("[JavaNetworkManagerImpl] Read packet (%d bytes) from %s%n", length, uuid);

            if (packetHandler != null) {
                System.out.printf("[JavaNetworkManagerImpl] Dispatching packet to handler for %s%n", uuid);
                packetHandler.accept(uuid, raw);
            } else {
                System.err.println("[JavaNetworkManagerImpl] No packet handler for connection " + uuid);
            }
        } catch (IOException e) {
            System.err.println("[JavaNetworkManagerImpl] IO error reading packet for " + uuid + ": " + e.getMessage());
        } catch (Exception e) {
            System.err.println("[JavaNetworkManagerImpl] Unexpected error reading packet for " + uuid + ": " + e.getMessage());
        }
    }

    public void sendInitialChunk(UUID playerId, int chunkX, int chunkZ) {
        System.out.printf("[JavaNetworkManagerImpl] Sending initial chunk (%d, %d) to %s%n", chunkX, chunkZ, playerId);
        JavaClientConnection conn = connections.get(playerId);
        if (conn == null) {
            System.err.println("[JavaNetworkManagerImpl] No connection found for " + playerId);
            return;
        }

        try {
            JavaChunkDataAdpt chunk = new JavaChunkDataAdpt(chunkX, chunkZ);
            sendPacket(playerId, chunk);
        } catch (Exception e) {
            System.err.println("[JavaNetworkManagerImpl] Failed to send initial chunk: " + e.getMessage());
        }
    }

    public void handleLoginSuccess(UUID playerId) {
        System.out.println("[JavaNetworkManagerImpl] Handling login success for " + playerId);

        JavaJoinGameAdpt joinGame = new JavaJoinGameAdpt();
        System.out.println("[JavaNetworkManagerImpl] Sending JoinGame...");
        sendPacket(playerId, joinGame);

        SBPlayerSession session = SBPlayerSessionManager.getInstance().get(playerId);
        if (session == null) {
            System.err.println("[JavaNetworkManagerImpl] No session found for " + playerId);
            return;
        }

        int teleportId = session.getAndIncrementTeleportId();
        JavaPlayerPositionAndLookAdpt look = new JavaPlayerPositionAndLookAdpt(
                session.getX(), session.getY(), session.getZ(),
                session.getYaw(), session.getPitch(), teleportId
        );
        System.out.println("[JavaNetworkManagerImpl] Sending PlayerPositionAndLook...");
        sendPacket(playerId, look);

        System.out.println("[JavaNetworkManagerImpl] Sending spawn chunk...");
        sendInitialChunk(playerId, 0, 0);

        System.out.println("[JavaNetworkManagerImpl] Login sequence complete for " + playerId);
    }

    @Override
    public void setPacketHandler(BiConsumer<UUID, byte[]> handler) {
        this.packetHandler = handler;
        System.out.println("[JavaNetworkManagerImpl] Packet handler registered.");
    }

    @Override
    public void sendPacket(UUID playerId, byte[] packetData) {
        JavaClientConnection conn = connections.get(playerId);
        if (conn != null) {
            conn.send(packetData);
            System.out.printf("[JavaNetworkManagerImpl] Sent %d byte raw packet to %s%n", packetData.length, playerId);
        } else {
            System.err.println("[JavaNetworkManagerImpl] No connection for " + playerId);
        }
    }

    public void sendPacket(UUID playerId, JavaPacketAdapter<?> adapter) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            DataOutputStream dos = new DataOutputStream(baos);

            // ✅ Use registry to fetch the correct packet ID dynamically
            int packetId = JavaPacketRegistry.getInstance().getPacketId(adapter);
            VarIntUtils.writeVarInt(dos, packetId);

            adapter.write(dos);

            byte[] out = baos.toByteArray();
            sendPacket(playerId, out);

            System.out.printf("[JavaNetworkManagerImpl] Sent packet [%s] (ID: %d, %d bytes) to %s%n",
                    adapter.getClass().getSimpleName(), packetId, out.length, playerId);
        } catch (IOException e) {
            System.err.printf("[JavaNetworkManagerImpl] Error writing packet [%s]: %s%n",
                    adapter.getClass().getSimpleName(), e.getMessage());
        }
    }

    @Override
    public void setProtocolState(UUID uuid, SBProtocolState state) {
        protocolStates.put(uuid, state);
        System.out.printf("[JavaNetworkManagerImpl] Protocol state set to %s for %s%n", state, uuid);
    }

    @Override
    public SBProtocolState getProtocolState(UUID uuid) {
        SBProtocolState state = protocolStates.getOrDefault(uuid, SBProtocolState.DISCONNECTED);
        System.out.printf("[JavaNetworkManagerImpl] Protocol state for %s is %s%n", uuid, state);
        return state;
    }

    @Override
    public void removeProtocolState(UUID uuid) {
        protocolStates.remove(uuid);
        System.out.println("[JavaNetworkManagerImpl] Removed protocol state for " + uuid);
    }

    @Override
    public void start() {
        System.out.println("[JavaNetworkManagerImpl] Java network manager started.");
    }
}
