package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jnetwork;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.login.CommonLoginSuccessPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.keepalive.CommonServerKeepAlivePacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.movement.*;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.world.CommonChunkData;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.status.*;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.javaregistry.JavaPacketRegistry;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javakeepaliveadapters.JavaServerKeepAliveAdpt;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaloginadapters.*;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javamovement.JavaConfirmTeleportAdpt;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javamovement.JavaPlayerPositionAndLookAdpt;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaworld.JavaChunkDataAdpt;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javastatusadapters.JavaPongAdpt;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javastatusadapters.JavaStatusResponseAdpt;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javahandshakepackets.JavaHandshakePacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javaloginpackets.JavaJoinGamePacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javaloginpackets.JavaLoginStartPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javastatuspackets.JavaStatusResponsePacket;
import com.daddyzilla.sbengine.sbcore.sbnetwork.networkprotocol.SBPlayerSessionManager;
import com.daddyzilla.sbengine.sbcore.sbnetwork.networkprotocol.SBProtocolState;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class JavaSocketListener {

    private final int port;
    private final JavaNetworkManagerImpl manager;
    private final ExecutorService connectionPool;
    private final SBPlayerSessionManager sessionManager;

    public JavaSocketListener(int port, JavaNetworkManagerImpl manager) {
        this.port = port;
        this.manager = manager;
        this.connectionPool = Executors.newCachedThreadPool();
        this.sessionManager = SBPlayerSessionManager.getInstance();
    }

    public void start() {
        new Thread(() -> {
            try (ServerSocket serverSocket = new ServerSocket(port, 50, InetAddress.getByName("0.0.0.0"))) {
                System.out.println("[JavaSocketListener] Bound to 0.0.0.0:" + port);
                while (!Thread.currentThread().isInterrupted()) {
                    System.out.println("[JavaSocketListener] Waiting for connection...");
                    Socket clientSocket = serverSocket.accept();
                    System.out.println("[JavaSocketListener] Accepted connection from: " + clientSocket.getInetAddress());
                    connectionPool.submit(() -> handleClient(clientSocket));
                }
            } catch (IOException e) {
                System.err.println("[JavaSocketListener] Socket binding failed: " + e.getMessage());
                e.printStackTrace();
            }
        }, "JavaSocketListener-Main").start();
    }

    private JavaPacketRegistry.Phase mapProtocolStateToPhase(SBProtocolState state) {
        return switch (state) {
            case HANDSHAKE -> JavaPacketRegistry.Phase.HANDSHAKE;
            case STATUS -> JavaPacketRegistry.Phase.STATUS;
            case LOGIN -> JavaPacketRegistry.Phase.LOGIN;
            case PLAY -> JavaPacketRegistry.Phase.PLAY;
            default -> throw new IllegalArgumentException("Unknown protocol state: " + state);
        };
    }

    private void handleClient(Socket socket) {
        UUID connectionId = UUID.randomUUID();

        try (DataInputStream in = new DataInputStream(socket.getInputStream());
             DataOutputStream out = new DataOutputStream(socket.getOutputStream())) {

            System.out.println("[JavaSocketListener] New connection: " + connectionId);
            manager.setProtocolState(connectionId, SBProtocolState.HANDSHAKE);
            JavaPacketRegistry registry = JavaPacketRegistry.getInstance();
            JavaPacketRegistry.Phase currentPhase;

            boolean loggedIn = false;
            String username = null;
            UUID playerId = null;

            while (!socket.isClosed()) {
                try {
                   if (in.available() > 0) {
                        int packetLength = VarIntUtils.readVarInt(in);
                        byte[] packetData = new byte[packetLength];
                        in.readFully(packetData);

                        DataInputStream packetIn = new DataInputStream(new ByteArrayInputStream(packetData));
                        int packetId = VarIntUtils.readVarInt(packetIn);

                        currentPhase = mapProtocolStateToPhase(manager.getProtocolState(connectionId));
                        System.out.println("[Recv] Packet ID: 0x" + Integer.toHexString(packetId) + " @Phase: " + currentPhase);

                        JavaPacketAdapter<?> adapter = registry.createAdapter(
                            currentPhase, packetId, JavaPacketRegistry.Direction.SERVERBOUND);

                        if (adapter == null) {
                            System.err.println("[Warn] No adapter for packet ID " + packetId + " in phase " + currentPhase);
                            continue;
                        }


                        try {
                            adapter.read(packetIn);
                            System.out.println("[Parse] Successfully parsed: " + adapter.getClass().getSimpleName());
                        } catch (IOException ex) {
                            System.err.println("[Error] Failed to read packet: " + ex.getMessage());
                            continue;
                        }

                        JavaPacket packet = adapter.getCorePacket();

                        if (packet instanceof JavaHandshakePacket handshake) {
                            manager.setProtocolState(connectionId, handshake.getNextState());
                            System.out.println("[Handshake] Address=" + handshake.getServerAddress() +
                                    ", Port=" + handshake.getServerPort() +
                                    ", Next=" + handshake.getNextState());

                        } else if (packet instanceof CommonStatusRequestPacket) {
                            System.out.println("[Status] Status request received.");
                            String json = """
                            {
                              "version": {
                                "name": "SBEngine 1.20",
                                "protocol": 763
                              },
                              "players": {
                                "max": 100,
                                "online": 1,
                                "sample": []
                              },
                              "description": {
                                "text": "Welcome to Shellbound!"
                              }
                            }
                            """;
                            // Send status response via adapter
                            JavaStatusResponsePacket statusPacket = new JavaStatusResponsePacket(json);
                            JavaStatusResponseAdpt statusAdapter = new JavaStatusResponseAdpt(statusPacket);
                            statusAdapter.write(out);
                            out.flush();

                        } else if (packet instanceof CommonPingPacket ping) {
                            System.out.println("[Status] Ping received: " + ping.getPayload());
                            CommonPongPacket pongPacket = new CommonPongPacket(ping.getPayload());
                            JavaPongAdpt pongAdapter = new JavaPongAdpt(pongPacket);
                            pongAdapter.write(out);
                            out.flush();

                        } else if (packet instanceof JavaLoginStartPacket login) {
                            username = login.getUsername();
                            playerId = UUID.nameUUIDFromBytes(("OfflinePlayer:" + username).getBytes(StandardCharsets.UTF_8));
                            System.out.println("[Login] " + username + " ? " + playerId);

                            sessionManager.createSession(playerId);
                            System.out.println("[SBPlayerSessionManager] Created session for: " + playerId);

                            // Send login success via adapter
                            CommonLoginSuccessPacket loginSuccessPacket = new CommonLoginSuccessPacket(playerId.toString(), username);
                            JavaLoginSuccessAdpt loginSuccessAdapter = new JavaLoginSuccessAdpt(loginSuccessPacket);
                            loginSuccessAdapter.write(out);

                            manager.setProtocolState(connectionId, SBProtocolState.PLAY);

                            // Send join game via adapter
                            JavaJoinGamePacket joinGamePacket = new JavaJoinGamePacket(1);
                            JavaJoinGameAdpt joinGameAdapter = new JavaJoinGameAdpt(joinGamePacket);
                            joinGameAdapter.write(out);

                            // Send player position and look via adapter
                            PlayerPositionAndLookPacket posPacket = new PlayerPositionAndLookPacket(0, 64, 0, 0f, 0f);
                            JavaPlayerPositionAndLookAdpt posAdapter = new JavaPlayerPositionAndLookAdpt(posPacket);
                            posAdapter.write(out);
                            System.out.println("[Send] Sent PlayerPositionAndLookPacket: x=0.0, y=64.0, z=0.0, yaw=0.0, pitch=0.0");

                            // Send confirm teleport via adapter
                            ConfirmTeleportPacket confirmTeleportPacket = new ConfirmTeleportPacket(0);
                            JavaConfirmTeleportAdpt confirmTeleportAdapter = new JavaConfirmTeleportAdpt(confirmTeleportPacket);
                            confirmTeleportAdapter.write(out);
                            System.out.println("[Send] Sent ConfirmTeleportPacket with ID 0");

                            // Send chunk data via adapter
                            CommonChunkData chunk = manager.getCommonChunkManager().getChunk(0, 0);
                            JavaChunkDataAdpt chunkDataAdapter = new JavaChunkDataAdpt(0, 0, chunk);
                            chunkDataAdapter.write(out);
                            System.out.println("[Send] Sent chunk data at (0, 0)");

                            // Send keep alive via adapter
                            CommonServerKeepAlivePacket keepAlivePacket = new CommonServerKeepAlivePacket(1L);
                            JavaServerKeepAliveAdpt keepAliveAdapter = new JavaServerKeepAliveAdpt(keepAlivePacket);
                            keepAliveAdapter.write(out);

                            out.flush();

                            loggedIn = true;
                            System.out.println("[PLAY] " + username + " has entered the world");

                        } else if (loggedIn && currentPhase == JavaPacketRegistry.Phase.PLAY) {
                            if (packet instanceof PlayerPositionPacket p) {
                                sessionManager.updatePosition(playerId, p.getX(), p.getY(), p.getZ(), 0, 0, p.isOnGround());
                                System.out.println("[PLAY] Position update from " + playerId);
                            } else if (packet instanceof PlayerLookPacket p) {
                                sessionManager.updatePosition(playerId, 0, 0, 0, p.getYaw(), p.getPitch(), p.isOnGround());
                                System.out.println("[PLAY] Look update from " + playerId);
                            } else if (packet instanceof PlayerPosLookPacket p) {
                                sessionManager.updatePosition(playerId, p.getX(), p.getY(), p.getZ(), p.getYaw(), p.getPitch(), p.isOnGround());
                                System.out.println("[PLAY] Position+Look update from " + playerId);
                            } else if (packet instanceof ConfirmTeleportPacket tp) {
                                System.out.println("[PLAY] Received teleport confirmation for ID: " + tp.getTeleportId());
                            } else {
                                System.out.println("[PLAY] Unhandled packet: " + packet.getClass().getSimpleName());
                            }
                        } else {
                            System.out.println("[Other] Packet not handled: " + packet.getClass().getSimpleName());
                        }
                    }

                    Thread.sleep(10);
                } catch (EOFException | SocketException disconnect) {
                    System.out.println("[Disconnect] Client disconnected: " + disconnect.getMessage());
                    break;
                } catch (Exception readErr) {
                    System.err.println("[Error] Connection error: " + readErr.getMessage());
                    readErr.printStackTrace();
                    break;
                }
            }

        } catch (Exception e) {
            System.err.println("[Error] Connection failed: " + e.getMessage());
            e.printStackTrace();
        } finally {
            manager.removeProtocolState(connectionId);
            sessionManager.removeSession(connectionId);
            try {
                socket.close();
            } catch (IOException ignored) {}
            System.out.println("[Cleanup] Closed socket and cleaned up session for: " + connectionId);
        }
    }
}
