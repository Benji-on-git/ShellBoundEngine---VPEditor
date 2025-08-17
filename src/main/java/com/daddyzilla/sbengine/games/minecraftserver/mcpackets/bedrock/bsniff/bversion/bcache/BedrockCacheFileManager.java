package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bversion.bcache;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksnifftypes.BedrockSniffedPacket;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonArrayData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonArrayLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonElementLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonObjectLogic;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbdeserializers.json.SBJsonParser;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbdeserializers.json.SBJsonTokenizer;

import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class BedrockCacheFileManager {

    private static final Path CACHE_DIR = Paths.get("resources/cache/bedrockcache");
    private static final String CACHE_FILENAME = "sniffed_packets.json";

    // Save a list of packets to JSON cache file
    public static void saveCache(List<BedrockSniffedPacket> packets) throws IOException {
        if (!Files.exists(CACHE_DIR)) {
            Files.createDirectories(CACHE_DIR);
        }
        Path filePath = CACHE_DIR.resolve(CACHE_FILENAME);

        // Convert packets to SBJsonArrayLogic
        List<SBJsonElementLogic> packetJsonList = new ArrayList<>();
        for (BedrockSniffedPacket packet : packets) {
            packetJsonList.add(packet.toJson());
        }

        SBJsonArrayLogic rootArray = new SBJsonArrayLogic();
        SBJsonArrayData rootArrayData = (SBJsonArrayData) rootArray.getData();

        for (SBJsonElementLogic elem : packetJsonList) {
            rootArrayData.getElements().add(elem.getData());
        }

        // Serialize to JSON string
        String jsonString = rootArray.toJsonString();

        // Write to file
        try (BufferedWriter writer = Files.newBufferedWriter(filePath)) {
            writer.write(jsonString);
        }
    }

    // Load cached packets from JSON cache file
    public static List<BedrockSniffedPacket> loadCache() throws IOException {
        Path filePath = CACHE_DIR.resolve(CACHE_FILENAME);
        if (!Files.exists(filePath)) {
            return new ArrayList<>();
        }

        String content = Files.readString(filePath);

        // Tokenize and parse JSON content
        SBJsonTokenizer tokenizer = new SBJsonTokenizer(content);
        SBJsonParser parser = new SBJsonParser(tokenizer);
        SBJsonElementLogic root = SBJsonElementLogic.wrap(parser.parse());

        if (!(root instanceof SBJsonArrayLogic arrayLogic)) {
            throw new IOException("Invalid cache format: root is not a JSON array");
        }

        List<BedrockSniffedPacket> packets = new ArrayList<>();
        for (SBJsonElementLogic elem : arrayLogic.toList()) {
            if (elem instanceof SBJsonObjectLogic objLogic) {
                packets.add(BedrockSniffedPacket.fromJson(objLogic));
            }
        }

        // Log loaded packets info
        System.out.println("[Cache] Loaded " + packets.size() + " sniffed packets from cache.");
        for (BedrockSniffedPacket p : packets) {
            System.out.println(" - Packet ID: " + p.getPacketId() + ", Name: " + p.getName());
        }

        System.out.println("[Cache] Saved sniffed packets cache to " + CACHE_DIR.resolve(CACHE_FILENAME));
        System.out.println("[Cache] Total packets saved: " + packets.size());

        return packets;
    }
}
