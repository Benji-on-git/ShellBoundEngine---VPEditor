package com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface;

@FunctionalInterface
public interface SBUniversalInterface<T> {
    T create(Object... args);
}
