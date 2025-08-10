package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jnetwork;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javakeepaliveadapters.*;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaloginadapters.*;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaaction.*;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaanim.*;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javamovement.*;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaplayer.*;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaworld.*;

public class JavaPlayPacketRouter {

    private final Map<Integer, Class<? extends JavaPacketAdapter<?>>> playPacketAdapterMap = new HashMap<>();

    public JavaPlayPacketRouter() {
        // Register adapter classes instead of data packets
        register(0x00, JavaConfirmTeleportAdpt.class);
        register(0x04, JavaPlayerPositionAdpt.class);
        register(0x05, JavaPlayerPosLookAdpt.class);
        register(0x06, JavaPlayerLookAdpt.class);
        register(0x0F, JavaClientKeepAliveAdpt.class);
        register(0x14, JavaChatMessageAdpt.class);
        register(0x16, JavaPlayerCommandAdpt.class);
        register(0x1F, JavaHeldItemChangeAdpt.class);
        register(0x21, JavaInteractEntityAdpt.class);
        register(0x22, JavaChunkDataAdpt.class);
        register(0x24, JavaJoinGameAdpt.class);
        register(0x28, JavaPlayerAbilitiesAdpt.class);
        register(0x2C, JavaAnimationAdpt.class);
        register(0x2F, JavaUseItemAdpt.class);
        register(0x31, JavaBlockPlaceAdpt.class);
        register(0x34, JavaPlayerInfoAdpt.class);
        register(0x39, JavaPlayerPosLookAdpt.class); // Server → Client
        register(0x05, JavaSpawnPlayerAdpt.class);  // Server → Client
    }

    private void register(int id, Class<? extends JavaPacketAdapter<?>> adapterClass) {
        playPacketAdapterMap.put(id, adapterClass);
    }

    /**
     * Routes the given packet ID and payload bytes to the corresponding packet adapter,
     * which parses the data and returns the adapter instance.
     */
    public JavaPacketAdapter<?> route(int packetId, byte[] payload) throws IOException {
        Class<? extends JavaPacketAdapter<?>> adapterClass = playPacketAdapterMap.get(packetId);
        if (adapterClass == null) {
            System.out.println("[PlayRouter] Unknown PLAY packet ID: 0x" + Integer.toHexString(packetId));
            return null;
        }

        try {
            JavaPacketAdapter<?> adapter = adapterClass.getDeclaredConstructor().newInstance();
            adapter.read(new DataInputStream(new ByteArrayInputStream(payload)));
            System.out.println("[PlayRouter] Received: " + adapterClass.getSimpleName());
            return adapter;
        } catch (Exception e) {
            throw new IOException("Failed to instantiate packet adapter: " + adapterClass.getSimpleName(), e);
        }
    }
}
