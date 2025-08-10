package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksniffering;

import java.io.File;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bversion.bmanifest.BedrockVersionManifest;

public class BedrockVersionManifestLoader {

    public static BedrockVersionManifest loadManifest() {
        BedrockVersionManifest manifest = new BedrockVersionManifest();

        File dir = new File("plugins/jars/bedrock");
        if (!dir.exists()) {
            System.err.println("[Sniffer] Bedrock JARs folder missing: " + dir.getAbsolutePath());
            return manifest;
        }

        File[] files = dir.listFiles((_, name) -> name.endsWith(".bds"));
        if (files == null) return manifest;

        for (File file : files) {
            // Expects naming pattern: Vanilla-<protocolId>.bds
            String name = file.getName(); // e.g. Vanilla-671.bds
            String[] parts = name.split("-");
            if (parts.length == 2 && parts[1].endsWith(".bds")) {
                String protocolId = parts[1].replace(".bds", "");
                manifest.register(protocolId, file);
            }
        }

        return manifest;
    }
}
