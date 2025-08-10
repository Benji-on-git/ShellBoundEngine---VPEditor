package com.daddyzilla.sbengine.sbcore.sbnetwork.networkprotocol;

import java.io.IOException;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork.BedrockNetworkManagerImpl;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksniffregistry.BedrockSniffedPacketRegistry;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksniffregistry.BedrockSniffedPhaseRegistry;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksniffregistry.BedrockSniffedVersionRegistry;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.javaregistry.JavaPacketRegistry;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jnetwork.JavaNetworkManagerImpl;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jnetwork.JavaSocketListener;

/**
 * Central hub responsible for initializing and managing both
 * Java and Bedrock platform network listeners and dispatching logic.
 */
public class SBCentralNetworkHub {

    private final JavaSocketListener javaListener;
    private final BedrockNetworkManagerImpl bedrockManager;
    private final SBCentralPacketDispatch dispatcher;

    public SBCentralNetworkHub() {
        // Retrieve singleton network managers
        JavaNetworkManagerImpl javaManager = JavaNetworkManagerImpl.getInstance();
        this.bedrockManager = BedrockNetworkManagerImpl.getInstance();

        // Retrieve packet registries
        JavaPacketRegistry javaRegistry = JavaPacketRegistry.getInstance();
        BedrockSniffedPacketRegistry packetRegistry = BedrockSniffedPacketRegistry.getInstance();
        BedrockSniffedPhaseRegistry phaseRegistry = new BedrockSniffedPhaseRegistry();
        BedrockSniffedVersionRegistry versionRegistry = new BedrockSniffedVersionRegistry();

        // Initialize and set the central dispatcher
        SBCentralPacketDispatch.init(javaManager, bedrockManager, javaRegistry,
                packetRegistry, phaseRegistry, versionRegistry);
        this.dispatcher = SBCentralPacketDispatch.getInstance();

        // Bind dispatcher to Bedrock manager
        this.bedrockManager.setDispatcher(dispatcher);

        // Java listener (TCP)
        this.javaListener = new JavaSocketListener(25565, javaManager);
    }

    public void startAll() throws IOException {
        System.out.println("[SBCentralNetworkHub] Starting listeners...");
        javaListener.start();         // Start Java socket listener
        bedrockManager.start();       // Start Bedrock RakNet listener
    }
}
