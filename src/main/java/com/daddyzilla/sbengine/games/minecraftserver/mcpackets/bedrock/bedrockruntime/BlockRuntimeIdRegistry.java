package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrockruntime;

import java.util.HashMap;
import java.util.Map;

/**
 * Maps Java block IDs or names to Bedrock runtime IDs.
 * Runtime IDs are Bedrock-specific and depend on protocol version.
 */
public class BlockRuntimeIdRegistry {

    private static final Map<Integer, Integer> legacyIdToRuntime = new HashMap<>();
    private static final Map<String, Integer> nameToRuntime = new HashMap<>();

    static {
        // TEMP: Legacy ID mappings (to be replaced with data-driven approach)
        legacyIdToRuntime.put(0, 0); // air
        legacyIdToRuntime.put(1, 1); // stone
        legacyIdToRuntime.put(2, 2); // grass block

        // TEMP: Name-based mappings (example)
        nameToRuntime.put("minecraft:air", 0);
        nameToRuntime.put("minecraft:stone", 1);
        nameToRuntime.put("minecraft:grass_block", 2);
    }

    /**
     * Returns the Bedrock runtime ID for a given legacy Java block ID.
     * @param blockId Java block ID (e.g., 1 = stone)
     * @return Bedrock runtime ID (e.g., 1)
     */
    public static int fromLegacyId(int blockId) {
        return legacyIdToRuntime.getOrDefault(blockId, 0); // fallback to air
    }

    /**
     * Returns the Bedrock runtime ID for a given block name.
     * @param blockName Minecraft block name (e.g., "minecraft:stone")
     * @return Bedrock runtime ID
     */
    public static int fromBlockName(String blockName) {
        return nameToRuntime.getOrDefault(blockName, 0);
    }

    /**
     * (Planned) Loads runtime ID mapping from external JSON resource.
     * Future support for versioned Bedrock mappings.
     */
    public static void loadFromJson(/* InputStream jsonStream */) {
        // TODO: Parse Bedrock block palette JSON and populate nameToRuntime
    }

    public static void clearAll() {
        legacyIdToRuntime.clear();
        nameToRuntime.clear();
    }
} 
