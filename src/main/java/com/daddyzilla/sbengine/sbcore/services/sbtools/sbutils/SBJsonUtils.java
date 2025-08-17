package com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils;

import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.*;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.*;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbdeserializers.json.SBJsonParser;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbdeserializers.json.SBJsonTokenizer;

import java.io.*;
import java.nio.charset.StandardCharsets;

public class SBJsonUtils {

    /**
     * Parses JSON from an InputStream and returns the root as SBJsonObjectLogic.
     * Throws IOException if the root element is not a JSON object.
     */
    public static SBJsonObjectLogic readJson(InputStream stream) throws IOException {
        String json = readStreamToString(stream);
        SBJsonTokenizer tokenizer = new SBJsonTokenizer(json);
        SBJsonParser parser = new SBJsonParser(tokenizer);
        SBJsonElementData elementData = parser.parse();

        // Wrap the data element in its corresponding Logic wrapper
        SBJsonElementLogic logicElement = SBJsonElementLogic.wrap(elementData);

        // Ensure root is an object logic type
        if (!(logicElement instanceof SBJsonObjectLogic)) {
            throw new IOException("Root element is not a JSON object");
        }

        return (SBJsonObjectLogic) logicElement;
    }

    private static String readStreamToString(InputStream stream) throws IOException {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while((line = reader.readLine()) != null) {
                sb.append(line);
            }
            return sb.toString();
        }
    }

    // You may add more utility methods here if needed

}
