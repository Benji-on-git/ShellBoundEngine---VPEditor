package com.daddyzilla.sbengine.sbcore.productionlayer.lists.listslogic;

import com.daddyzilla.sbengine.sbcore.componentlayer.universal.logic.UniversalRegistryLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryInterface.PersistentInterface;
import com.daddyzilla.sbengine.sbcore.productionlayer.lists.listsdata.CacheListData;

import java.util.Collection;
import java.util.Set;

/**
 * Logic class for managing cache instances through a universal registry.
 */
public class CacheListLogic extends UniversalRegistryLogic<PersistentInterface<?>, CacheListData> {

    public CacheListLogic(CacheListData data) {
        super(data);
    }

    public void register(String name, PersistentInterface<?> cache) {
        data.getNameToCache().put(name.toLowerCase(), cache);
    }

    public PersistentInterface<?> get(String name) {
        return data.getNameToCache().get(name.toLowerCase());
    }

    public Set<String> getAllNames() {
        return data.getNameToCache().keySet();
    }

    public Collection<PersistentInterface<?>> getAllCaches() {
        return data.getNameToCache().values();
    }
}
