package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksniffering;

import java.io.File;
import java.io.IOException;
import java.net.InetSocketAddress;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksniffregistry.BedrockSniffedVersionRegistry;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksnifftypes.BedrockSniffedPacketPhase;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksnifftypes.BedrockSniffedPacketVersion;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bversion.bmanifest.BedrockVersionManifest;

public class BedrockSniffOrLoad {

    // === Triggered by SBEngine login phase to sniff missing protocol ===
    public static int sniffProtocolVersion(InetSocketAddress address) {
        System.out.println("[BedrockSniffOrLoad] Fake-sniffing version for address: " + address);
        return 594; // Stub version – replace with real handshake logic if needed
    }

    // === Triggered by BedrockLoginStart or NetworkManager when unknown version seen ===
    public static void ensureVersionLoaded(int protocolVersion) {
        String protocolId = String.valueOf(protocolVersion);
        sniffOrLoad(protocolId);
    }

    // === Loads and sniffs protocol JAR if not already cached ===
    public static void sniffOrLoad(String protocolId) {
        if (BedrockSniffedVersionRegistry.contains(protocolId)) {
            System.out.println("[Sniffer] Version already cached for protocol: " + protocolId);
            return;
        }

        BedrockVersionManifest manifest = BedrockVersionManifestLoader.loadManifest();
        File executable = manifest.getJarFile(protocolId); // technically .bds now

        if (executable == null || !executable.exists()) {
            System.err.println("[Sniffer] Missing Bedrock server binary for protocol: " + protocolId);
            return;
        }

        System.out.println("[Sniffer] Launching Bedrock server for protocol: " + protocolId);
        try {
            ProcessBuilder pb = new ProcessBuilder(executable.getAbsolutePath());
            pb.inheritIO();
            Process process = pb.start();

            Thread.sleep(3000); // Simulated wait for sniffing
            process.destroy();

            // Stub sniff result
            BedrockSniffedPacketVersion version = new BedrockSniffedPacketVersion(protocolId);
            version.addPhase(new BedrockSniffedPacketPhase("login"));
            version.addPhase(new BedrockSniffedPacketPhase("play"));

            BedrockSniffedVersionRegistry.register(version);
            System.out.println("[Sniffer] Registered version for protocol: " + protocolId);

        } catch (IOException | InterruptedException e) {
            System.err.println("[Sniffer] Error while sniffing protocol " + protocolId);
            e.printStackTrace();
        }
    }
}
