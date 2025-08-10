package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.dimensions;

import java.util.List;
import java.util.Map;

/**
 * Represents a Minecraft dimension's data for the dimension registry.
 * This is a data-only class modeling all relevant properties used in the dimension codec.
 */
public class CommonDimension {

    private String name; // e.g., "minecraft:overworld"
    private long fixedTime; // -1 if no fixed time, else fixed time in ticks
    private boolean hasCeiling;
    private boolean ultraWarm;
    private boolean natural;
    private boolean shrunk;

    // Biome registry for this dimension (map biome name -> biome data)
    private Map<String, CommonBiome> biomeRegistry;

    // Effects reference string (e.g., "minecraft:overworld")
    private String effects;

    // Ambient light level (0-15)
    private int ambientLight;

    // Logical height of the dimension (e.g., 256)
    private int logicalHeight;

    // Coordinate scale (used for portals, e.g., 8 for Nether)
    private double coordinateScale;

    // List of spawn target positions (each with x,y,z coordinates)
    private List<CommonSpawnTarget> spawnTargets;

    // Additional properties can be added here for completeness

    public CommonDimension() {}

    // Getters and setters for all fields

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long getFixedTime() {
        return fixedTime;
    }

    public void setFixedTime(long fixedTime) {
        this.fixedTime = fixedTime;
    }

    public boolean isHasCeiling() {
        return hasCeiling;
    }

    public void setHasCeiling(boolean hasCeiling) {
        this.hasCeiling = hasCeiling;
    }

    public boolean isUltraWarm() {
        return ultraWarm;
    }

    public void setUltraWarm(boolean ultraWarm) {
        this.ultraWarm = ultraWarm;
    }

    public boolean isNatural() {
        return natural;
    }

    public void setNatural(boolean natural) {
        this.natural = natural;
    }

    public boolean isShrunk() {
        return shrunk;
    }

    public void setShrunk(boolean shrunk) {
        this.shrunk = shrunk;
    }

    public Map<String, CommonBiome> getBiomeRegistry() {
        return biomeRegistry;
    }

    public void setBiomeRegistry(Map<String, CommonBiome> biomeRegistry) {
        this.biomeRegistry = biomeRegistry;
    }

    public String getEffects() {
        return effects;
    }

    public void setEffects(String effects) {
        this.effects = effects;
    }

    public int getAmbientLight() {
        return ambientLight;
    }

    public void setAmbientLight(int ambientLight) {
        this.ambientLight = ambientLight;
    }

    public int getLogicalHeight() {
        return logicalHeight;
    }

    public void setLogicalHeight(int logicalHeight) {
        this.logicalHeight = logicalHeight;
    }

    public double getCoordinateScale() {
        return coordinateScale;
    }

    public void setCoordinateScale(double coordinateScale) {
        this.coordinateScale = coordinateScale;
    }

    public List<CommonSpawnTarget> getSpawnTargets() {
        return spawnTargets;
    }

    public void setSpawnTargets(List<CommonSpawnTarget> spawnTargets) {
        this.spawnTargets = spawnTargets;
    }

    /**
     * Inner class representing a spawn target coordinate.
     */
    public static class CommonSpawnTarget {
        private double x;
        private double y;
        private double z;

        public CommonSpawnTarget() {}

        public CommonSpawnTarget(double x, double y, double z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }

        public double getX() {
            return x;
        }

        public void setX(double x) {
            this.x = x;
        }

        public double getY() {
            return y;
        }

        public void setY(double y) {
            this.y = y;
        }

        public double getZ() {
            return z;
        }

        public void setZ(double z) {
            this.z = z;
        }
    }

    /**
     * Inner class representing biome data for the biome registry.
     * This is a placeholder and should be expanded as needed.
     */
    public static class CommonBiome {
        private String name; // biome identifier, e.g. "minecraft:plains"
        private int temperature;
        private int downfall;
        private Map<String, Object> additionalProperties; // any extra biome data

        public CommonBiome() {}

        public CommonBiome(String name, int temperature, int downfall) {
            this.name = name;
            this.temperature = temperature;
            this.downfall = downfall;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getTemperature() {
            return temperature;
        }

        public void setTemperature(int temperature) {
            this.temperature = temperature;
        }

        public int getDownfall() {
            return downfall;
        }

        public void setDownfall(int downfall) {
            this.downfall = downfall;
        }

        public Map<String, Object> getAdditionalProperties() {
            return additionalProperties;
        }

        public void setAdditionalProperties(Map<String, Object> additionalProperties) {
            this.additionalProperties = additionalProperties;
        }
    }
}
