package com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface;

import java.io.File;

public interface PersistentInterface<T> extends SBCacheInterface<T> {
    void loadFromFile(File file);
    void saveToFile(File file);

    /**
     * Return the data container (or logic) backing this persistent interface.
     */
    PersistentInterface<T> getData();
}
