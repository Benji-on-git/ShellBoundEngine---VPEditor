package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jnetwork;

import com.daddyzilla.sbengine.sbcore.sbnetwork.networkprotocol.SBProtocolState;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.javaregistry.JavaPacketStreamBuilder;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;
import com.daddyzilla.sbengine.sbcore.sbnetwork.networkprotocol.SBConnection;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.UUID;

public class JavaClientConnection implements Runnable, SBConnection {

    private final Socket socket;
    private final JavaNetworkManager manager;
    private final UUID uuid;
    private SBProtocolState state;
    private int protocolVersion;

    // === KeepAlive Tracking ===
    private long lastKeepAliveId;
    private long lastKeepAliveSentTime;

    public JavaClientConnection(Socket socket) {
        this.socket = socket;
        this.manager = JavaNetworkManagerImpl.getInstance();
        this.uuid = UUID.randomUUID(); // You can later replace this with actual handshake UUID
        this.state = SBProtocolState.HANDSHAKE;
        this.protocolVersion = -1; // Unknown until handshake
    }

    // === KeepAlive Accessors ===
    public long getLastKeepAliveId() {
        return lastKeepAliveId;
    }

    public void setLastKeepAliveId(long lastKeepAliveId) {
        this.lastKeepAliveId = lastKeepAliveId;
    }

    public long getLastKeepAliveSentTime() {
        return lastKeepAliveSentTime;
    }

    public void setLastKeepAliveSentTime(long lastKeepAliveSentTime) {
        this.lastKeepAliveSentTime = lastKeepAliveSentTime;
    }

    public InputStream getInputStream() throws IOException {
        return socket.getInputStream();
    }

    public OutputStream getOutputStream() throws IOException {
        return socket.getOutputStream();
    }

    public Socket getSocket() {
        return socket;
    }

    // SBConnection Implementation

    @Override
    public UUID getPlayerId() {
        return uuid;
    }

    @Override
    public InetSocketAddress getAddress() {
        return (InetSocketAddress) socket.getRemoteSocketAddress();
    }

    @Override
    public int getProtocolVersion() {
        return protocolVersion;
    }

    @Override
    public void setProtocolVersion(int protocolVersion) {
        this.protocolVersion = protocolVersion;
    }

    @Override
    public SBProtocolState getState() {
        return state;
    }

    @Override
    public void setState(SBProtocolState newState) {
        this.state = newState;
    }

    @Override
    public JavaPacket readIncomingPacket(byte[] raw) {
        return JavaPacketStreamBuilder.read(raw);
    }

    public void send(byte[] data) {
        try {
            this.getOutputStream().write(data);
            this.getOutputStream().flush();
        } catch (IOException e) {
            System.err.println("[JavaClientConnection] Failed to send packet: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void run() {
        System.out.println("[JavaClientConnection] Thread started for: " + socket.getRemoteSocketAddress());
        try (DataInputStream in = new DataInputStream(getInputStream())) {
            while (!socket.isClosed()) {
                if (in.available() > 0) {
                    System.out.println("[JavaClientConnection] Incoming data detected.");
                    manager.readPacket(this, in);
                }
                Thread.sleep(10); // Avoid busy wait
            }
        } catch (IOException e) {
            System.err.println("[JavaClientConnection] IO Error: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("[JavaClientConnection] Unexpected Error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                socket.close();
            } catch (IOException ignored) {}
        }
    }
}
