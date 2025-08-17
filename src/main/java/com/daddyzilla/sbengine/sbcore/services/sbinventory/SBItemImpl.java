package com.daddyzilla.sbengine.sbcore.services.sbinventory;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class SBItemImpl implements SBItem {

    private String material;
    private String displayName;
    private List<String> lore;
    private int amount;

    public SBItemImpl(String material) {
        this.material = material;
        this.displayName = "";
        this.lore = new ArrayList<>();
        this.amount = 1;
    }

    @Override
    public String getMaterial() {
        return material;
    }

    @Override
    public void setMaterial(String material) {
        this.material = material;
    }

    @Override
    public String getDisplayName() {
        return displayName;
    }

    @Override
    public void setDisplayName(String name) {
        this.displayName = name;
    }

    @Override
    public List<String> getLore() {
        return lore;
    }

    @Override
    public void setLore(List<String> lore) {
        this.lore = lore != null ? lore : new ArrayList<>();
    }

    @Override
    public int getAmount() {
        return amount;
    }

    @Override
    public void setAmount(int amount) {
        this.amount = Math.max(1, amount);
    }

    @Override
    public boolean equals(SBItem other) {
        if (other == null) return false;
        return material.equalsIgnoreCase(other.getMaterial()) &&
               Objects.equals(displayName, other.getDisplayName());
    }
}
