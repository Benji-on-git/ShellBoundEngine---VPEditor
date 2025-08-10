package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.entity;

import java.util.ArrayList;
import java.util.List;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

/**
 * Protocol-agnostic entity metadata container with typed entries.
 */
public class CommonEntityMetadataPacket implements JavaPacket {

    private int entityId;
    private List<MetadataEntry> metadata = new ArrayList<>();

    public int getEntityId() {
        return entityId;
    }

    public void setEntityId(int entityId) {
        this.entityId = entityId;
    }

    public List<MetadataEntry> getMetadata() {
        return metadata;
    }

    public void setMetadata(List<MetadataEntry> metadata) {
        this.metadata = metadata;
    }

    public void addEntry(MetadataEntry entry) {
        this.metadata.add(entry);
    }

    // Base metadata entry
    public static abstract class MetadataEntry {
        protected final int index;

        protected MetadataEntry(int index) {
            this.index = index;
        }

        public int getIndex() {
            return index;
        }

        public abstract Object getValue();

        public abstract MetadataType getType();

        // Optionally implement equals/hashCode/toString here
    }

    // Metadata types enumeration
    public enum MetadataType {
        BYTE, INT, FLOAT, STRING, CHAT, ITEM, BOOLEAN, ROTATION,
        POSITION, OPTIONAL_POSITION, DIRECTION, OPTIONAL_UUID, 
        BLOCK_POSITION, OPTIONAL_BLOCK_POSITION, PARTICLE, VILLAGER_DATA,
        // Add more types as Minecraft adds them in the future
        UNKNOWN
    }

    // Concrete metadata entry classes for each type

    public static class ByteEntry extends MetadataEntry {
        private final byte value;

        public ByteEntry(int index, byte value) {
            super(index);
            this.value = value;
        }

        @Override
        public Byte getValue() {
            return value;
        }

        @Override
        public MetadataType getType() {
            return MetadataType.BYTE;
        }
    }

    public static class IntEntry extends MetadataEntry {
        private final int value;

        public IntEntry(int index, int value) {
            super(index);
            this.value = value;
        }

        @Override
        public Integer getValue() {
            return value;
        }

        @Override
        public MetadataType getType() {
            return MetadataType.INT;
        }
    }

    public static class FloatEntry extends MetadataEntry {
        private final float value;

        public FloatEntry(int index, float value) {
            super(index);
            this.value = value;
        }

        @Override
        public Float getValue() {
            return value;
        }

        @Override
        public MetadataType getType() {
            return MetadataType.FLOAT;
        }
    }

    public static class StringEntry extends MetadataEntry {
        private final String value;

        public StringEntry(int index, String value) {
            super(index);
            this.value = value;
        }

        @Override
        public String getValue() {
            return value;
        }

        @Override
        public MetadataType getType() {
            return MetadataType.STRING;
        }
    }

    public static class BooleanEntry extends MetadataEntry {
        private final boolean value;

        public BooleanEntry(int index, boolean value) {
            super(index);
            this.value = value;
        }

        @Override
        public Boolean getValue() {
            return value;
        }

        @Override
        public MetadataType getType() {
            return MetadataType.BOOLEAN;
        }
    }

    // Add other entry types similarly (e.g. UUIDEntry, PositionEntry, ItemEntry)

    // Override equals, hashCode, and toString for all entry types as needed
}
