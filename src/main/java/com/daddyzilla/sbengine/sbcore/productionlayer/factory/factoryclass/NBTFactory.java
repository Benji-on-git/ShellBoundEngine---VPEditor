package com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryclass;

import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachelogic.NBTCacheLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.NBTTagInterface;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.SBUniversalInterface;

import java.util.Map;
import java.util.Objects;

public class NBTFactory implements SBUniversalInterface<NBTTagInterface> {

    private final Map<Byte, SBUniversalInterface<NBTTagInterface>> registry;
    private final NBTCacheLogic cache;

    public NBTFactory(Map<Byte, SBUniversalInterface<NBTTagInterface>> registry, NBTCacheLogic cache) {
        this.registry = registry;
        this.cache = cache;
    }

    @Override
    public NBTTagInterface create(Object... args) {
        if (args.length == 0 || !(args[0] instanceof Byte id)) {
            throw new IllegalArgumentException("NBTFactory requires the tag ID as the first argument.");
        }

        String key = Byte.toString(id); // Optional: for cache consistency

        if (cache.contains(key)) {
            return Objects.requireNonNull(cache.get(key));
        }

        SBUniversalInterface<NBTTagInterface> factory = registry.get(id);
        if (factory == null) {
            throw new IllegalArgumentException("Unknown NBT tag ID: " + id);
        }

        // Pass remaining args to the actual tag factory
        Object[] tagArgs = new Object[args.length - 1];
        System.arraycopy(args, 1, tagArgs, 0, tagArgs.length);

        NBTTagInterface tag = factory.create(tagArgs);
        cache.put(key, tag);
        return tag;
    }

    public void clearCache() {
        cache.clear();
    }
}
