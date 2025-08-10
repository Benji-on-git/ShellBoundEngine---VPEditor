package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bversion.bcache;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksniffregistryinstance.BedrockSniffedPacketRegistryInst;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksnifftypes.BedrockSniffedPacket;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonObjectLogic;

import java.io.FileWriter;
import java.io.IOException;
import java.util.Map;

public class BedrockSniffedRegistryJsonCache {

    public static void savePacketRegistry(String filepath) throws IOException {
        Map<Integer, BedrockSniffedPacket> packets = BedrockSniffedPacketRegistryInst.getInstance().getAll();


        // Create a SBJsonObjectLogic to hold all packets keyed by packet ID
        SBJsonObjectLogic rootJson = new SBJsonObjectLogic();

        for (Map.Entry<Integer, BedrockSniffedPacket> entry : packets.entrySet()) {
            int packetId = entry.getKey();
            BedrockSniffedPacket packet = entry.getValue();

            // Assuming BedrockSniffedPacket has a method to convert to SBJsonObjectLogic
            SBJsonObjectLogic packetJson = packet.toJson();

            rootJson.add(String.valueOf(packetId), packetJson);
        }

        String jsonString = rootJson.toJsonString();

        try (FileWriter writer = new FileWriter(filepath)) {
            writer.write(jsonString);
        }
    }
}
