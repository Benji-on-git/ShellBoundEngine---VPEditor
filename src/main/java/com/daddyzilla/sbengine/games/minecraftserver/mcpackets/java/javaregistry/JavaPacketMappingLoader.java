package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.javaregistry;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonElementLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonObjectLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonPrimitiveLogic;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbdeserializers.json.SBJsonParser;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbdeserializers.json.SBJsonTokenizer;

public class JavaPacketMappingLoader {

    /**
     * Loads protocol packet ID mappings from a JSON resource file.
     *
     * @param registry The JavaPacketIdReg to load mappings into.
     * @param protocolVersion The numeric protocol version (e.g., 760).
     * @param resourcePath The path to the JSON resource (e.g., "/protocols/1_20_1.json").
     * @throws Exception on I/O or parse error.
     */
    public static void loadProtocolMappings(JavaPacketIdReg registry, int protocolVersion, String resourcePath) throws Exception {
        try (InputStream is = JavaPacketMappingLoader.class.getResourceAsStream(resourcePath)) {
            if (is == null) {
                throw new Exception("Resource not found: " + resourcePath);
            }

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                StringBuilder jsonText = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    jsonText.append(line);
                }

                // Parse JSON using your tokenizer and parser
                SBJsonTokenizer tokenizer = new SBJsonTokenizer(jsonText.toString());
                SBJsonParser parser = new SBJsonParser(tokenizer);
                var elementData = parser.parse();

                // Wrap into SBJsonElementLogic
                SBJsonElementLogic root = SBJsonElementLogic.wrap(elementData);

                if (!(root instanceof SBJsonObjectLogic rootObj)) {
                    throw new Exception("Root element is not a JSON object");
                }

                Map<String, Integer> mapping = new HashMap<>();

                for (String key : rootObj.keySet()) {
                    SBJsonElementLogic elem = rootObj.get(key);
                    if (elem instanceof SBJsonPrimitiveLogic prim && prim.isNumber()) {
                        mapping.put(key, prim.getAsInt());
                    }
                }

                registry.loadProtocolMapping(protocolVersion, mapping);

                System.out.println("[JavaPacketMappingLoader] Loaded protocol " + protocolVersion + " mapping from " + resourcePath);
            }
        }
    }
}
