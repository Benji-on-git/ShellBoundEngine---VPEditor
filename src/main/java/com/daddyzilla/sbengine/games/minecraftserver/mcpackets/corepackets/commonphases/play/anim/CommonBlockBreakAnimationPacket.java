package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.anim;

import com.daddyzilla.sbengine.games.minecraftserver.mcdata.SBBlockPosition;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

public class CommonBlockBreakAnimationPacket implements JavaPacket {

    private int entityId;
    private SBBlockPosition position;
    private int stage;

    public CommonBlockBreakAnimationPacket() {}

    public int getEntityId() {
        return entityId;
    }

    public void setEntityId(int entityId) {
        this.entityId = entityId;
    }

    public SBBlockPosition getPosition() {
        return position;
    }

    public void setPosition(SBBlockPosition position) {
        this.position = position;
    }

    public int getStage() {
        return stage;
    }

    public void setStage(int stage) {
        this.stage = stage;
    }
}
