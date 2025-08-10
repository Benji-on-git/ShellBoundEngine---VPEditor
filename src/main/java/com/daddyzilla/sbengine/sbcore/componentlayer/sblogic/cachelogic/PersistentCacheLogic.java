package com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.cachelogic;

import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonElementLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryInterface.PersistentInterface;

import java.util.Set;
import java.io.File;

public interface PersistentCacheLogic<T> extends PersistentInterface<T> {
    T get(String key);
    void put(String key, T value);
    void remove(String key);
    void clear();
    boolean contains(String key);
    T getOrCreate(String key);
    T fromJson(SBJsonElementLogic json);
    Set<String> getAllKeys();

    void saveToFile(File file);
    void loadFromFile(File file);
}
