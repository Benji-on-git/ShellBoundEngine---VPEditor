package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksniffering.BedrockSniffOrLoad;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksniffregistryinstance.BedrockSniffedPacketRegistryInst;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksnifftypes.BedrockSniffedPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.world.CommonChunkData;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.world.CommonChunkManager;
import com.daddyzilla.sbengine.sbcore.sbnetwork.networkprotocol.*;
import com.daddyzilla.sbengine.sbcore.services.sbchat.ChatManager;

import java.io.*;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetSocketAddress;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.BiConsumer;

public class BedrockNetworkManagerImpl implements SBNetworkManager {

    private static final BedrockNetworkManagerImpl instance = new BedrockNetworkManagerImpl();
    public static BedrockNetworkManagerImpl getInstance() {
        return instance;
    }

    private final Map<UUID, SBProtocolState> protocolStates = new ConcurrentHashMap<>();
    private final Map<UUID, BedrockClientConnection> connections = new ConcurrentHashMap<>();
    private final BedrockSessionManager sessionManager = new BedrockSessionManager();
    private final ScheduledExecutorService keepaliveExecutor = Executors.newScheduledThreadPool(1);
    private final Map<UUID, ScheduledFuture<?>> keepaliveTasks = new ConcurrentHashMap<>();
    private final Map<UUID, String> playerNames = new ConcurrentHashMap<>();

    private BiConsumer<UUID, byte[]> externalPacketHandler;
    private DatagramSocket sendSocket;
    private BedrockRakNetListener rakNetListener;
    private SBCentralPacketDispatch dispatcher;
    private ChatManager chatManager;
    private CommonChunkManager chunkManager;

    public void setChunkManager(CommonChunkManager chunkManager) {
        this.chunkManager = chunkManager;
    }

    public void setDispatcher(SBCentralPacketDispatch dispatcher) {
        this.dispatcher = dispatcher;
    }

    public void setChatManager(ChatManager chatManager) {
        this.chatManager = chatManager;
        this.chatManager.registerListener(this::sendChatMessageToPlayer);
    }

    @Override
    public void start() throws IOException {
        sendSocket = new DatagramSocket();
        rakNetListener = new BedrockRakNetListener(19134, this, dispatcher);
        rakNetListener.start();
        System.out.println("[BedrockNetworkManager] Listening on UDP port 19134");
    }

    public Collection<BedrockClientConnection> getAllConnections() {
        return connections.values();
    }

    public void handleNewConnection(UUID uuid, InetSocketAddress address) {
        System.out.println("[BedrockNetworkManager] New connection from " + address + ", UUID: " + uuid);
        BedrockClientConnection connection = new BedrockClientConnection(uuid, address);
        connections.put(uuid, connection);
        sessionManager.registerSession(uuid, address);
        protocolStates.put(uuid, SBProtocolState.LOGIN);
        startKeepalive(uuid);

        int detectedProtocol = BedrockSniffOrLoad.sniffProtocolVersion(address);
        connection.setProtocolVersion(detectedProtocol);
        System.out.println("[Sniffer] Detected protocol version: " + detectedProtocol);
        BedrockSniffOrLoad.ensureVersionLoaded(detectedProtocol);
        System.out.println("[Sniffer] Sniffer triggered for protocol: " + detectedProtocol);
    }

    private void startKeepalive(UUID uuid) {
        ScheduledFuture<?> task = keepaliveExecutor.scheduleAtFixedRate(() -> {
            try {
                sendEncapsulated(uuid, new byte[]{0x00}, Reliability.RELIABLE);
                System.out.println("[BedrockNetworkManager] Keepalive sent to " + uuid);
            } catch (Exception e) {
                System.err.println("[BedrockNetworkManager] Keepalive failed for " + uuid + ": " + e.getMessage());
                removeProtocolState(uuid);
            }
        }, 0, 5, TimeUnit.SECONDS);
        keepaliveTasks.put(uuid, task);
    }

    private void sendEncapsulated(UUID uuid, byte[] payload, Reliability reliability) {
        InetSocketAddress address = sessionManager.getAddress(uuid);
        if (address == null) {
            System.err.println("[BedrockNetworkManager] No address found for UUID " + uuid);
            return;
        }

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             DataOutputStream dos = new DataOutputStream(baos)) {

            dos.writeByte(0x84);  // RakNet packet header for connected peer encapsulated packet
            dos.writeByte(reliability.ordinal());
            dos.writeShort(payload.length + 1);
            dos.write(payload);

            sendPacket(uuid, baos.toByteArray());
        } catch (IOException e) {
            System.err.println("[BedrockNetworkManager] Failed to send encapsulated packet: " + e.getMessage());
        }
    }

    @Override
    public void sendPacket(UUID playerId, byte[] packetData) {
        InetSocketAddress address = sessionManager.getAddress(playerId);
        if (address == null) {
            System.err.println("[BedrockNetworkManager] Cannot send packet: no address for player " + playerId);
            return;
        }

        try {
            DatagramPacket packet = new DatagramPacket(packetData, packetData.length, address.getAddress(), address.getPort());
            sendSocket.send(packet);
            System.out.println("[BedrockNetworkManager] Sent packet to " + address);
        } catch (IOException e) {
            System.err.println("[BedrockNetworkManager] Failed to send packet: " + e.getMessage());
        }
    }

    public void sendPlayStatus(UUID uuid, int statusCode) {
        BedrockSniffedPacket packet = BedrockSniffedPacketRegistryInst.getInstance().get("play_status");
        if (packet != null) {
            packet.setField("statusCode", statusCode);
            sendTo(uuid, packet);
        } else {
            System.err.println("[BedrockNetworkManager] Missing packet: play_status");
        }
    }

    public void sendResourcePacks(UUID uuid) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             DataOutputStream dos = new DataOutputStream(baos)) {

            dos.writeByte(0x06);
            dos.writeBoolean(false);
            dos.writeShort(0);
            dos.writeShort(0);

            sendEncapsulated(uuid, baos.toByteArray(), Reliability.RELIABLE);
            System.out.println("[BedrockNetworkManager] Sent ResourcePacks to " + uuid);
        } catch (IOException e) {
            System.err.println("[BedrockNetworkManager] Failed to send ResourcePacks: " + e.getMessage());
        }
    }

    public void sendStartGamePacket(UUID uuid) {
        setProtocolState(uuid, SBProtocolState.PLAY);

        BedrockSniffedPacket startGame = BedrockSniffedPacketRegistryInst.getInstance().get("start_game");
        if (startGame != null) {
            sendTo(uuid, startGame);
        } else {
            System.err.println("[BedrockNetworkManager] Missing packet: start_game");
        }

        CommonChunkData chunk = getCommonChunkForPlayer(uuid, 0, 0);
        BedrockSniffedPacket chunkPacket = BedrockSniffedPacketRegistryInst.getInstance().get("chunk_data");
        if (chunkPacket != null) {
            chunkPacket.setField("chunk", chunk);
            sendTo(uuid, chunkPacket);
        } else {
            System.err.println("[BedrockNetworkManager] Missing packet: chunk_data");
        }

        BedrockSniffedPacket move = BedrockSniffedPacketRegistryInst.getInstance().get("move_player");
        if (move != null) {
            move.setField("uuid", uuid);
            move.setField("x", 0);
            move.setField("y", 70);
            move.setField("z", 0);
            move.setField("yaw", 0f);
            move.setField("pitch", 0f);
            sendTo(uuid, move);
        } else {
            System.err.println("[BedrockNetworkManager] Missing packet: move_player");
        }
    }

    private CommonChunkData getCommonChunkForPlayer(UUID uuid, int chunkX, int chunkZ) {
        if (chunkManager != null) {
            return chunkManager.generateChunk(chunkX, chunkZ);
        }
        return new CommonChunkData(chunkX, chunkZ);
    }

    private void sendChatMessageToPlayer(UUID playerId, String message) {
        BedrockSniffedPacket text = BedrockSniffedPacketRegistryInst.getInstance().get("text");
        if (text != null) {
            text.setField("message", message);
            sendTo(playerId, text);
        }
    }

    @Override
    public void setPacketHandler(BiConsumer<UUID, byte[]> handler) {
        this.externalPacketHandler = handler;
    }

    @Override
    public void setProtocolState(UUID uuid, SBProtocolState state) {
        protocolStates.put(uuid, state);
        System.out.println("[BedrockNetworkManager] Protocol state for " + uuid + " set to " + state);
    }

    @Override
    public SBProtocolState getProtocolState(UUID uuid) {
        return protocolStates.getOrDefault(uuid, SBProtocolState.DISCONNECTED);
    }

    @Override
    public void removeProtocolState(UUID uuid) {
        System.out.println("[BedrockNetworkManager] Removing protocol state and connection for UUID: " + uuid);
        protocolStates.remove(uuid);
        connections.remove(uuid);
        sessionManager.removeSession(uuid);
        ScheduledFuture<?> task = keepaliveTasks.remove(uuid);
        if (task != null) task.cancel(true);
        playerNames.remove(uuid);
    }

    public SBConnection getConnection(UUID uuid) {
        return connections.get(uuid);
    }

    public void handleBedrockPacket(UUID uuid, byte[] raw) {
        System.out.println("[BedrockNetworkManager] Received packet from " + uuid + ", size: " + raw.length);
        if (externalPacketHandler != null) {
            externalPacketHandler.accept(uuid, raw);
        }
    }

    public void registerPlayer(UUID playerId, String username) {
        playerNames.put(playerId, username);
        System.out.println("[BedrockNetworkManager] Registered player: " + username + " (" + playerId + ")");
    }

    // Send dynamic sniffed packet
    public static void sendTo(UUID playerId, BedrockSniffedPacket packet) {
        try {
            System.out.println("[Send] Sending packet '" + packet.getName() + "' (ID: " + packet.getPacketId() + ") to player " + playerId);
            byte[] data = packet.toBytes();
            getInstance().sendEncapsulated(playerId, data, Reliability.RELIABLE);
        } catch (IOException e) {
            System.err.println("[BedrockNetworkManager] Failed to serialize and send packet: " + packet.getName());
            e.printStackTrace();
        }
    }

    // Send static packet adapter
    public static void sendTo(UUID playerId, BedrockPacketAdapter<?> adapter) {
        try {
            byte[] data = adapter.toBytes();
            getInstance().sendEncapsulated(playerId, data, Reliability.RELIABLE);
        } catch (IOException e) {
            System.err.println("[BedrockNetworkManager] Failed to serialize and send adapter packet: " + adapter.getClass().getSimpleName());
            e.printStackTrace();
        }
    }

    private enum Reliability {
        UNRELIABLE, UNRELIABLE_SEQUENCED, RELIABLE, RELIABLE_ORDERED, RELIABLE_SEQUENCED
    }
}
