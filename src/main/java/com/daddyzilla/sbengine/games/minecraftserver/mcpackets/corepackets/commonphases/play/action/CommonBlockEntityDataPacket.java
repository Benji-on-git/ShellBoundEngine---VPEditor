package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.action;

import com.daddyzilla.sbengine.games.minecraftserver.mcdata.SBBlockPosition;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.NBTTagInterface;

public class CommonBlockEntityDataPacket implements JavaPacket {

    private SBBlockPosition position;
    private NBTTagInterface nbtData; // Use NBTTag interface here

    public CommonBlockEntityDataPacket() {}

    public SBBlockPosition getPosition() {
        return position;
    }

    public void setPosition(SBBlockPosition position) {
        this.position = position;
    }

    public NBTTagInterface getNbtData() {
        return nbtData;
    }

    public void setNbtData(NBTTagInterface nbtData) {
        this.nbtData = nbtData;
    }
}
