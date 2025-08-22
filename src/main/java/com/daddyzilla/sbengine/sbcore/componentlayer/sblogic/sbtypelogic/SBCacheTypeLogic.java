/**
 * ===============================================================
 *  SBEngine - SBCacheTypeLogic
 * ===============================================================
 *  Layer: Component (Logic) — SBType + Persistent
 *
 *  Purpose
 *  -------
 *  Provides logic for SBEngine's internal type cache system:
 *   • Caches mappings of SBTypeInterface instances by name and class
 *   • Supports optional persistence to file (load/save stubs included)
 *   • Integrates with SBType system for serialization and parsing
 *   • Exposes dynamic method resolution through SBMethodResolver
 *
 *  Responsibilities
 *  ----------------
 *  • Define "cache" as a registered SBType
 *  • Manage name → type and class → type lookup maps
 *  • Provide helpers for caching and retrieval
 *  • Support optional persistence hooks (File-backed cache)
 *  • Allow reflective/dynamic access to cache operations
 * ===============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbtypelogic;

import com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbtypedata.SBCacheTypeData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonElementLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonPrimitiveLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.PersistentInterface;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.SBTypeInterface;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonPrimitiveData;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class SBCacheTypeLogic implements SBTypeInterface<SBCacheTypeData>, SBMethodResolver, PersistentInterface<SBCacheTypeData> {

    private final SBCacheTypeData data;
    @SuppressWarnings("unused")
    private final File cacheFile;  // Optional file reference for saving/loading

    public SBCacheTypeLogic() {
        this.data = new SBCacheTypeData();
        this.cacheFile = null;
    }

    public SBCacheTypeLogic(SBCacheTypeData data) {
        this.data = data;
        this.cacheFile = null;
    }

    public SBCacheTypeLogic(SBCacheTypeData data, File cacheFile) {
        this.data = data;
        this.cacheFile = cacheFile;
        // optionally load from file here if needed
    }

    // --- SBCacheInterface methods ---

    @Override
    public SBCacheTypeData get(String key) {
        // Returning entire cache because this cache is global; adjust as needed
        return key == null ? null : data;
    }

    @Override
    public void put(String key, SBCacheTypeData value) {
        // Typically this cache represents global mappings, so ignore or implement as needed
    }

    @Override
    public void remove(String key) {
        // Not applicable or no-op for global cache
    }

    @Override
    public void clear() {
        data.clear();
    }

    @Override
    public boolean contains(String key) {
        // Adjust logic here if you want real key checking
        return key != null;
    }

    // --- PersistentInterface methods ---

    @Override
    public PersistentInterface<SBCacheTypeData> getData() {
        return this; // Return this logic instance as PersistentInterface
    }

    @Override
    public void loadFromFile(File file) {
        // Implement loading logic here if needed
    }

    @Override
    public void saveToFile(File file) {
        // Implement saving logic here if needed
    }

    // --- SBTypeInterface methods ---

    @Override
    public SBCacheTypeData parse(Object input, Map<String, Object> context) {
        if (input instanceof SBCacheTypeData cache) return cache;
        return data;
    }

    @Override
    public String getName() {
        return "cache";
    }

    @Override
    public Class<SBCacheTypeData> getTypeClass() {
        return SBCacheTypeData.class;
    }

    @Override
    public void write(DataOutputStream out, SBCacheTypeData value, Map<String, Object> context) throws IOException {
        out.writeInt(0); // placeholder
    }

    @Override
    public SBCacheTypeData read(DataInputStream in, Map<String, Object> context) throws IOException {
        in.readInt(); // placeholder
        return new SBCacheTypeData();
    }

    @Override
    public SBJsonElementLogic toJson(SBCacheTypeData value) {
        return new SBJsonPrimitiveLogic(new SBJsonPrimitiveData("[[cache]]"));
    }

    @Override
    public SBCacheTypeData fromJson(SBJsonElementLogic json) {
        return data; // Not reconstructible from JSON
    }

    // --- Additional helper methods ---

    public Optional<SBTypeInterface<?>> getByName(String name) {
        return Optional.ofNullable(data.nameToType.get(name));
    }

    public Optional<SBTypeInterface<?>> getByClass(Class<?> clazz) {
        return Optional.ofNullable(data.classToType.get(clazz));
    }

    public void cacheByName(String name, SBTypeInterface<?> type) {
        data.nameToType.put(name, type);
    }

    public void cacheByClass(Class<?> clazz, SBTypeInterface<?> type) {
        data.classToType.put(clazz, type);
    }

    public void clearAll() {
        clear();
    }

    // --- SBMethodResolver methods ---

    @Override
    public Set<String> getAvailableMethods() {
        return Set.of(
                "getByName", "getByClass", "cacheByName", "cacheByClass", "clearAll",
                "getName", "getTypeClass", "parse", "fromJson", "toJson"
        );
    }

    @Override
    public Object invoke(String methodName, Map<String, Object> args) {
        return switch (methodName) {
            case "getByName" -> getByName((String) args.get("name")).orElse(null);
            case "getByClass" -> {
                Object cls = args.get("class");
                if (cls instanceof Class<?> c) {
                    yield getByClass(c).orElse(null);
                } else if (cls instanceof String className) {
                    try {
                        Class<?> c = Class.forName(className);
                        yield getByClass(c).orElse(null);
                    } catch (ClassNotFoundException e) {
                        yield null;
                    }
                } else yield null;
            }
            case "cacheByName" -> {
                cacheByName((String) args.get("name"), (SBTypeInterface<?>) args.get("type"));
                yield null;
            }
            case "cacheByClass" -> {
                Object clsObj = args.get("class");
                SBTypeInterface<?> type = (SBTypeInterface<?>) args.get("type");
                if (clsObj instanceof Class<?> c) {
                    cacheByClass(c, type);
                } else if (clsObj instanceof String className) {
                    try {
                        Class<?> c = Class.forName(className);
                        cacheByClass(c, type);
                    } catch (ClassNotFoundException ignored) {}
                }
                yield null;
            }
            case "clearAll" -> {
                clearAll();
                yield null;
            }
            case "getName" -> getName();
            case "getTypeClass" -> getTypeClass();
            case "parse" -> parse(args.get("value"), args);
            case "fromJson" -> fromJson((SBJsonElementLogic) args.get("json"));
            case "toJson" -> toJson((SBCacheTypeData) args.get("value"));
            default -> throw new IllegalArgumentException("Unknown method: " + methodName);
        };
    }
}
