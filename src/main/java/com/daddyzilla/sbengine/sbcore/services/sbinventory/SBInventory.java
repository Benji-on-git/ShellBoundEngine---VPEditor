package com.daddyzilla.sbengine.sbcore.services.sbinventory;

import java.util.UUID;

public interface SBInventory {

    int getSize();

    SBItem getItem(int slot);

    void setItem(int slot, SBItem item);

    void open(UUID playerId);

    void close(UUID playerId);
}
