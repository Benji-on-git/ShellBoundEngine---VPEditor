package com.daddyzilla.sbengine.sbcore.productionlayer.facade.facademanager;

import java.util.HashMap;
import java.util.Map;

import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.SBTypeInterface;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.SBUniversalInterface;

public class SBTypeFacadeManager<T extends SBTypeInterface<?>> {

    private final Map<String, Byte> nameToId = new HashMap<>();
    private final Map<Byte, SBUniversalInterface<T>> idToFactory = new HashMap<>();

    public void register(String name, byte id, SBUniversalInterface<T> factory) {
        nameToId.put(name.toLowerCase(), id);
        idToFactory.put(id, factory);
    }

    public byte getIdByName(String name) {
        return nameToId.getOrDefault(name.toLowerCase(), (byte) -1);
    }

    public T createById(byte id, Object... args) {
        SBUniversalInterface<T> factory = idToFactory.get(id);
        if (factory != null) {
            return factory.create(args);
        }
        throw new IllegalArgumentException("Unknown SBType ID: " + id);
    }

    public T createByName(String name, Object... args) {
        byte id = getIdByName(name);
        if (id == -1) {
            throw new IllegalArgumentException("Unknown SBType name: " + name);
        }
        return createById(id, args);
    }
}
