/**
 * ===============================================================
 *  SBEngine - UniversalRegistryLogic<T, D extends UniversalRegistryData<T>>
 * ===============================================================
 *  Layer: Component (Logic) — Universal Registry
 *
 *  Purpose
 *  -------
 *  Shared, generic logic for name/ID-addressable registries (e.g., NBT tags,
 *  JSON handlers, SBType codecs, caches, etc.). Provides a thin abstraction
 *  over {@link UniversalRegistryData} to:
 *    • register factories under a stable String name and byte ID
 *    • resolve IDs from names
 *    • create instances by ID or name
 *    • expose a read-only view of all registered factories
 *    • offer dynamic invocation via {@link SBMethodResolver}
 *
 *  Responsibilities
 *  ----------------
 *  • Keep registry operations (register/resolve/create) in one place
 *  • Normalize names to lowercase for consistent lookups
 *  • Enforce “unknown name/ID” errors on creation attempts
 *  • Provide a minimal, framework-agnostic API usable across subsystems
 *
 *  Thread-Safety
 *  -------------
 *  Depends on the backing maps in {@link UniversalRegistryData}. If those are
 *  concurrent (e.g., ConcurrentHashMap), this logic is safe for concurrent
 *  reads/writes. Otherwise, wrap externally.
 *
 *  Error Handling
 *  --------------
 *  • createByName(...) throws IllegalArgumentException if name is unknown
 *  • createById(...)   throws IllegalArgumentException if ID is unknown
 *
 *  Usage
 *  -----
 *    UniversalRegistryLogic<MyType, MyRegistryData> reg = new UniversalRegistryLogic<>(data);
 *    reg.register("foo", (byte)1, args -> new MyType(args...));
 *    byte id = reg.getIdByName("foo");           // -> 1
 *    MyType a = reg.createByName("foo");         // construct via factory
 *    MyType b = reg.createById((byte)1);         // equivalent by ID
 *
 *  Notes
 *  -----
 *  • This class contains generic behavior only; domain specifics live in the
 *    concrete factory implementations (SBUniversalInterface<T>).
 *  • getAll() synthesizes a name→factory view from the two maps.
 * ===============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.universal.logic;

import com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver;
import com.daddyzilla.sbengine.sbcore.componentlayer.universal.data.UniversalRegistryData;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.SBUniversalInterface;

import java.util.*;

/**
 * Shared logic base for all universal registries (NBT, JSON, SBType, Cache, etc.).
 * Provides dynamic resolution, method exposure, and factory registration.
 */
public class UniversalRegistryLogic<T, D extends UniversalRegistryData<T>> implements SBMethodResolver {

    protected final D data;

    public UniversalRegistryLogic(D data) {
        this.data = data;
    }

    /**
     * Registers a factory with a unique name and ID.
     */
    public void register(String name, byte id, SBUniversalInterface<T> factory) {
        data.nameToId.put(name.toLowerCase(), id);
        data.idToFactory.put(id, factory);
    }

    /**
     * Retrieves the ID associated with a name, or -1 if not found.
     */
    public byte getIdByName(String name) {
        return data.nameToId.getOrDefault(name.toLowerCase(), (byte) -1);
    }

    /**
     * Creates an instance from the registry using a byte ID and arguments.
     */
    public T createById(byte id, Object... args) {
        SBUniversalInterface<T> factory = data.idToFactory.get(id);
        if (factory != null) return factory.create(args);
        throw new IllegalArgumentException("Unknown ID: " + id);
    }

    /**
     * Creates an instance from the registry using a name and arguments.
     */
    public T createByName(String name, Object... args) {
        byte id = getIdByName(name);
        if (id == -1) throw new IllegalArgumentException("Unknown name: " + name);
        return createById(id, args);
    }

    /**
     * Returns a read-only map of all name-to-factory mappings.
     */
    public Map<String, SBUniversalInterface<T>> getAll() {
        Map<String, SBUniversalInterface<T>> all = new HashMap<>();
        for (Map.Entry<String, Byte> entry : data.nameToId.entrySet()) {
            SBUniversalInterface<T> factory = data.idToFactory.get(entry.getValue());
            if (factory != null) {
                all.put(entry.getKey(), factory);
            }
        }
        return Collections.unmodifiableMap(all);
    }

    // === Additional Accessors for Manager or Adapter Use ===

    public Map<String, Byte> getNameToId() {
        return data.nameToId;
    }

    public Map<Byte, SBUniversalInterface<T>> getIdToFactory() {
        return data.idToFactory;
    }

    public D getData() {
        return data;
    }

    // === Dynamic Method Support for SBMethodResolver ===

    @Override
    public Set<String> getAvailableMethods() {
        return Set.of("register", "getIdByName", "createById", "createByName", "getAll");
    }

    @Override
    public Object invoke(String methodName, Map<String, Object> args) {
        return switch (methodName) {
            case "register" -> {
                String name = (String) args.get("name");
                byte id = ((Number) args.get("id")).byteValue();
                @SuppressWarnings("unchecked")
                SBUniversalInterface<T> factory = (SBUniversalInterface<T>) args.get("factory");
                register(name, id, factory);
                yield null;
            }
            case "getIdByName" -> getIdByName((String) args.get("name"));
            case "createById" -> {
                byte id = ((Number) args.get("id")).byteValue();
                Object[] arguments = (Object[]) args.getOrDefault("args", new Object[0]);
                yield createById(id, arguments);
            }
            case "createByName" -> {
                String name = (String) args.get("name");
                Object[] arguments = (Object[]) args.getOrDefault("args", new Object[0]);
                yield createByName(name, arguments);
            }
            case "getAll" -> getAll();
            default -> throw new IllegalArgumentException("Unknown method: " + methodName);
        };
    }
}
