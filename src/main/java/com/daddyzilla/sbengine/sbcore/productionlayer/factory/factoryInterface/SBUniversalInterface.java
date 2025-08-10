package com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryInterface;

@FunctionalInterface
public interface SBUniversalInterface<T> {
    T create(Object... args);
}
