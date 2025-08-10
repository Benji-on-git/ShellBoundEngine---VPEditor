package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.world;

import com.daddyzilla.sbengine.games.minecraftserver.mcdata.SBBlockPosition;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

public class CommonBlockUpdatePacket implements JavaPacket {

    private SBBlockPosition position;
    private int blockStateId;

    public CommonBlockUpdatePacket() {}

    public CommonBlockUpdatePacket(SBBlockPosition position, int blockStateId) {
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
