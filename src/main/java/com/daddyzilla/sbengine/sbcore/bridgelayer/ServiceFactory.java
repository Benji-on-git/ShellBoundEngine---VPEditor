package com.daddyzilla.sbengine.sbcore.bridgelayer;

@FunctionalInterface
public interface ServiceFactory<T> {
    T create(Object... args);
}
