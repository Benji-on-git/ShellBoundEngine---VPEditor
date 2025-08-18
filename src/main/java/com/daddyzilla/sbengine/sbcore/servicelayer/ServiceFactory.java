package com.daddyzilla.sbengine.sbcore.servicelayer;

/** Generic factory for creating services/objects via (domain,name) lookups. */
@FunctionalInterface
public interface ServiceFactory<T> {
    T create(Object... args);
}
