package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.dimensions;

import java.util.HashMap;
import java.util.Map;

public class CommonDimensionRegistry {

    // Map dimension identifier string (e.g. "minecraft:overworld") to dimension data
    private Map<String, CommonDimension> dimensions = new HashMap<>();

    public CommonDimensionRegistry() {}

    public Map<String, CommonDimension> getDimensions() {
        return dimensions;
    }

    public void setDimensions(Map<String, CommonDimension> dimensions) {
        this.dimensions = dimensions;
    }

    public void addDimension(String id, CommonDimension dimension) {
        this.dimensions.put(id, dimension);
    }

    public CommonDimension getDimension(String id) {
        return this.dimensions.get(id);
    }
}
