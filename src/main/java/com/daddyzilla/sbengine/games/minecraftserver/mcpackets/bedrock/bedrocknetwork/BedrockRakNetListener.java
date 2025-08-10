package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork;

import com.daddyzilla.sbengine.sbcore.sbnetwork.networkprotocol.SBCentralPacketDispatch;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.UUID;

public class BedrockRakNetListener {

    private static final byte[] RAKNET_MAGIC = {
        0x00, (byte) 0xFF, (byte) 0xFF, 0x00, (byte) 0xFE, (byte) 0xFE, (byte) 0xFE, (byte) 0xFE,
        (byte) 0xFD, (byte) 0xFD, (byte) 0xFD, (byte) 0xFD, 0x12, 0x34, 0x56, 0x78
    };

    private static final int PROTOCOL_VERSION = 671;
    private static final String GAME_VERSION = "1.21.82";
    private static final long SERVER_GUID = System.currentTimeMillis();

    private final int port;
    @SuppressWarnings("unused")
    private final BedrockNetworkManagerImpl networkManager;
    private final SBCentralPacketDispatch dispatcher;
    private DatagramSocket socket;
    private volatile boolean running = false;

    public BedrockRakNetListener(int port, BedrockNetworkManagerImpl networkManager, SBCentralPacketDispatch dispatcher) {
        this.port = port;
        this.networkManager = networkManager;
        this.dispatcher = dispatcher;
    }

    public void start() {
        if (running) return;
        running = true;

        new Thread(() -> {
            try {
                socket = new DatagramSocket(null);
                socket.setReuseAddress(true);
                socket.setBroadcast(true);
                socket.setReceiveBufferSize(1024 * 1024);
                socket.bind(new InetSocketAddress("0.0.0.0", port));

                System.out.println("[RakNet] Bound to all interfaces on port " + port);

                new Thread(this::testExternalConnectivity).start();

                byte[] buffer = new byte[2048];
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);

                while (running) {
                    try {
                        socket.receive(packet);
                        byte[] data = Arrays.copyOfRange(packet.getData(), 0, packet.getLength());
                        handleIncomingPacket(packet.getAddress(), packet.getPort(), data);
                    } catch (IOException e) {
                        if (running) System.err.println("[RakNet] Receive error: " + e.getMessage());
                    }
                }
            } catch (Exception e) {
                System.err.println("[RakNet] Failed to start: " + e.getMessage());
                e.printStackTrace();
            } finally {
                stop();
            }
        }, "BedrockRakNetListener").start();
    }

    private void testExternalConnectivity() {
        try {
            Thread.sleep(2000);
            testPingResponse(InetAddress.getByName("127.0.0.1"));
            testPingResponse(InetAddress.getByName("192.168.50.82"));
            testPingResponse(InetAddress.getByName("255.255.255.255"));
        } catch (Exception e) {
            System.err.println("[Connectivity Test] Failed: " + e.getMessage());
        }
    }

    private void testPingResponse(InetAddress target) throws IOException {
        byte[] pingPacket = {0x01, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00};
        DatagramPacket packet = new DatagramPacket(pingPacket, pingPacket.length, target, port);
        socket.send(packet);
        System.out.println("[Connectivity Test] Sent ping to " + target.getHostAddress());
    }

    private void handleIncomingPacket(InetAddress address, int port, byte[] data) {
        System.out.printf("[Network] From %s:%d - %d bytes | First byte: 0x%02X%n",
                address.getHostAddress(), port, data.length, data.length > 0 ? data[0] : 0x00);

        if (data.length < 1) return;

        int packetId = data[0] & 0xFF;
        UUID playerId = UUID.nameUUIDFromBytes((address.toString() + port).getBytes());

        try {
            switch (packetId) {
                case 0x01 -> handleUnconnectedPing(data, address, port);
                case 0x05 -> handleOpenConnectionRequest1(data, address, port);
                case 0x07 -> handleOpenConnectionRequest2(data, address, port);
                case 0x09 -> handleConnectionRequest(data, address, port, playerId);
                case 0x1C -> System.out.println("[Network] Received pong response");
                default -> {
                    System.out.println("[Network] Forwarding packet ID: 0x" + Integer.toHexString(packetId));
                    dispatcher.handleBedrockPacket(playerId, data);
                }
            }
        } catch (IOException e) {
            System.err.println("[Network] Error handling packet: " + e.getMessage());
        }
    }

    private void handleUnconnectedPing(byte[] pingData, InetAddress address, int port) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(out);

        dos.writeByte(0x1C);
        dos.write(Arrays.copyOfRange(pingData, 1, 9)); // ping ID
        dos.writeLong(SERVER_GUID);
        dos.write(RAKNET_MAGIC);

        String motd = String.join(";", new String[]{
            "MCPE",
            "Welcome to SBEngine",
            GAME_VERSION,
            String.valueOf(PROTOCOL_VERSION),
            "0",
            "100",
            String.valueOf(SERVER_GUID),
            "SBEngine World",
            "Survival"
        });

        byte[] motdBytes = motd.getBytes(StandardCharsets.UTF_8);
        dos.writeShort(motdBytes.length);
        dos.write(motdBytes);

        sendPacket(out.toByteArray(), address, port);
        System.out.println("[Pong] Sent to " + address.getHostAddress());
    }

    private void sendPacket(byte[] data, InetAddress address, int port) throws IOException {
        if (socket == null || socket.isClosed()) return;
        DatagramPacket packet = new DatagramPacket(data, data.length, address, port);
        socket.send(packet);
    }

    public void stop() {
        running = false;
        if (socket != null) {
            socket.close();
            System.out.println("[RakNet] Stopped listening");
        }
    }

    private void handleOpenConnectionRequest1(byte[] data, InetAddress address, int port) {
        System.out.println("[RakNet] Received Open Connection Request 1 (UNIMPLEMENTED)");
    }

    private void handleOpenConnectionRequest2(byte[] data, InetAddress address, int port) {
        System.out.println("[RakNet] Received Open Connection Request 2 (UNIMPLEMENTED)");
    }

    private void handleConnectionRequest(byte[] data, InetAddress address, int port, UUID playerId) {
        System.out.println("[RakNet] Received Connection Request (UNIMPLEMENTED)");
    }
}
