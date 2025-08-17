package com.daddyzilla.sbengine.sbcore.services.sbinventory;

import java.util.List;

public interface SBItem {

    String getMaterial();

    void setMaterial(String material);

    String getDisplayName();

    void setDisplayName(String name);

    List<String> getLore();

    void setLore(List<String> lore);

    int getAmount();

    void setAmount(int amount);

    boolean equals(SBItem other);
}
