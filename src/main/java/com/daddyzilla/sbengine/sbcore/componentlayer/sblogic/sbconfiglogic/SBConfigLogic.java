/**
 * ===============================================================
 *  SBEngine - SBConfigLogic
 * ===============================================================
 *  Layer: Component (Logic) — SBConfig
 *
 *  Purpose
 *  -------
 *  Logic wrapper around SBConfigData, handling file I/O and JSON 
 *  manipulation for config files. Provides typed accessors and 
 *  supports dynamic method resolution through SBMethodResolver.
 *
 *  Responsibilities
 *  ----------------
 *  • Wraps SBConfigData and exposes SBJsonObjectLogic root
 *  • Loads/saves config files to disk
 *  • Allows typed getters (int, long, boolean, string, double, float)
 *  • Supports dot-path lookup ("database.mysql.host")
 *  • Integrates with SBMethodResolver for dynamic invocation
 * ===============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbconfiglogic;

import com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbconfigdata.SBConfigData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.*;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonElementLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonObjectLogic;
import com.daddyzilla.sbengine.sbcore.services.sbtools.deserializers.json.SBJsonParser;
import com.daddyzilla.sbengine.sbcore.services.sbtools.deserializers.json.SBJsonTokenizer;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Set;

/**
 * Logic wrapper around SBConfigData, handling file IO and JSON logic.
 * Also implements dynamic method invocation via SBMethodResolver.
 */
public class SBConfigLogic implements SBMethodResolver {

    private final SBConfigData data;
    private SBJsonObjectLogic rootLogic;

    // No-arg constructor for cache loading
    public SBConfigLogic() {
        this.data = new SBConfigData();
        this.rootLogic = new SBJsonObjectLogic(data.getRootData());
    }

    public SBConfigLogic(SBConfigData data) {
        this.data = data;
        this.rootLogic = new SBJsonObjectLogic(data.getRootData());
        load();
    }

    public SBConfigLogic(File file) {
        this(new SBConfigData(file));
    }

    public void load() {
        File file = data.getFile();

        try {
            if (!file.exists()) {
                SBJsonObjectData newRootData = new SBJsonObjectData();
                data.setRootData(newRootData);
                rootLogic = new SBJsonObjectLogic(newRootData);
                save(); // Create empty config file
                return;
            }

            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line.trim());
                }
            }

            SBJsonTokenizer tokenizer = new SBJsonTokenizer(sb.toString());
            SBJsonParser parser = new SBJsonParser(tokenizer);
            SBJsonElementData elementData = parser.parse();

            if (!(elementData instanceof SBJsonObjectData)) {
                throw new IOException("Root element is not a JSON object");
            }

            data.setRootData((SBJsonObjectData) elementData);
            rootLogic = new SBJsonObjectLogic(data.getRootData());

        } catch (IOException e) {
            e.printStackTrace();
            SBJsonObjectData fallback = new SBJsonObjectData();
            data.setRootData(fallback);
            rootLogic = new SBJsonObjectLogic(fallback);
        }
    }

    public void save() {
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(data.getFile()), StandardCharsets.UTF_8)) {
            writer.write(rootLogic.toJsonString());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public SBJsonObjectLogic getRootLogic() {
        return rootLogic;
    }

    public SBConfigData getData() {
        return data;
    }

    /**
     * Load from existing JSON object data without file IO.
     */
    public void loadFromData(SBJsonObjectData data) {
        this.data.setRootData(data);
        this.rootLogic = new SBJsonObjectLogic(data);
    }

    // --- Typed getter methods for config values ---

    public int getInt(String path, int defaultValue) {
        try {
            var element = getElementByPath(path);
            if (element != null && element.isPrimitive()) {
                return element.getAsInt();
            }
        } catch (Exception ignored) {}
        return defaultValue;
    }

    public long getLong(String path, long defaultValue) {
        try {
            var element = getElementByPath(path);
            if (element != null && element.isPrimitive()) {
                return Long.parseLong(element.getAsString());
            }
        } catch (Exception ignored) {}
        return defaultValue;
    }

    public boolean getBoolean(String path, boolean defaultValue) {
        try {
            var element = getElementByPath(path);
            if (element != null && element.isPrimitive()) {
                return element.getAsBoolean();
            }
        } catch (Exception ignored) {}
        return defaultValue;
    }

    public String getString(String path, String defaultValue) {
        try {
            var element = getElementByPath(path);
            if (element != null && element.isPrimitive()) {
                return element.getAsString();
            }
        } catch (Exception ignored) {}
        return defaultValue;
    }

    public double getDouble(String path, double defaultValue) {
        try {
            var element = getElementByPath(path);
            if (element != null && element.isPrimitive()) {
                return element.getAsDouble();
            }
        } catch (Exception ignored) {}
        return defaultValue;
    }

    public float getFloat(String path, float defaultValue) {
        try {
            var element = getElementByPath(path);
            if (element != null && element.isPrimitive()) {
                return (float) element.getAsDouble();
            }
        } catch (Exception ignored) {}
        return defaultValue;
    }

    /**
     * Retrieves nested SBJsonElementLogic by dot-separated path
     * Example: "database.mysql.host"
     */
    private SBJsonElementLogic getElementByPath(String path) {
        String[] parts = path.split("\\.");
        SBJsonElementLogic current = rootLogic;
        for (String part : parts) {
            if (!(current instanceof SBJsonObjectLogic obj)) return null;
            current = obj.get(part);
            if (current == null) return null;
        }
        return current;
    }

    // === SBMethodResolver Implementation ===

    @Override
    public Set<String> getAvailableMethods() {
        return Set.of("getInt", "getLong", "getBoolean", "getString", "getDouble", "getFloat");
    }

    @Override
    public Object invoke(String methodName, Map<String, Object> args) {
        String path = (String) args.get("path");
        Object defaultValue = args.get("default");

        if (path == null) throw new IllegalArgumentException("Missing 'path' argument");

        return switch (methodName) {
            case "getInt" -> getInt(path, defaultValue instanceof Integer ? (int) defaultValue : 0);
            case "getLong" -> getLong(path, defaultValue instanceof Long ? (long) defaultValue : 0L);
            case "getBoolean" -> getBoolean(path, defaultValue instanceof Boolean ? (boolean) defaultValue : false);
            case "getString" -> getString(path, defaultValue != null ? defaultValue.toString() : "");
            case "getDouble" -> getDouble(path, defaultValue instanceof Double ? (double) defaultValue : 0.0);
            case "getFloat" -> getFloat(path, defaultValue instanceof Float ? (float) defaultValue : 0f);
            default -> throw new IllegalArgumentException("Unknown method: " + methodName);
        };
    }
}
