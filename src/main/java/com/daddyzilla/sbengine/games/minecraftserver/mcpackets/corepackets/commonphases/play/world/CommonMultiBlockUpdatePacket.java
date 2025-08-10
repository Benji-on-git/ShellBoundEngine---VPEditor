package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.world;

import java.util.List;

import com.daddyzilla.sbengine.games.minecraftserver.mcdata.SBBlockPosition;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

public class CommonMultiBlockUpdatePacket implements JavaPacket {

    private int chunkX;
    private int chunkZ;
    private List<BlockUpdate> blockUpdates;

    public CommonMultiBlockUpdatePacket() {}

    public CommonMultiBlockUpdatePacket(int chunkX, int chunkZ, List<BlockUpdate> blockUpdates) {
        this.chunkX = chunkX;
        this.chunkZ = chunkZ;
        this.blockUpdates = blockUpdates;
    }

    public int getChunkX() {
        return chunkX;
    }

    public void setChunkX(int chunkX) {
        this.chunkX = chunkX;
    }

    public int getChunkZ() {
        return chunkZ;
    }

    public void setChunkZ(int chunkZ) {
        this.chunkZ = chunkZ;
    }

    public List<BlockUpdate> getBlockUpdates() {
        return blockUpdates;
    }

    public void setBlockUpdates(List<BlockUpdate> blockUpdates) {
        this.blockUpdates = blockUpdates;
    }

    public static class BlockUpdate {
        private SBBlockPosition position;
        private int blockStateId;

        public BlockUpdate() {}

        public BlockUpdate(SBBlockPosition position, int blockStateId) {
            this.position = position;
            this.blockStateId = blockStateId;
        }

        public SBBlockPosition getPosition() {
            return position;
        }

        public void setPosition(SBBlockPosition position) {
            this.position = position;
        }

        public int getBlockStateId() {
            return blockStateId;
        }

        public void setBlockStateId(int blockStateId) {
            this.blockStateId = blockStateId;
        }
    }
}
