package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksniffering;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bversion.bmanifest.BedrockVersionManifest;

public class BedrockSniffer {

    public static void sniffAll() {
        BedrockVersionManifest manifest = BedrockVersionManifestLoader.loadManifest();

        for (String protocolId : manifest.getAllProtocolIds()) {
            BedrockSniffOrLoad.sniffOrLoad(protocolId);
        }
    }
}
