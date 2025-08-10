package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.environment;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;

public class CommonTimeUpdatePacket implements JavaPacket {

    private long worldAge;
    private long timeOfDay;

    public CommonTimeUpdatePacket() {}

    public long getWorldAge() {
        return worldAge;
    }

    public void setWorldAge(long worldAge) {
        this.worldAge = worldAge;
    }

    public long getTimeOfDay() {
        return timeOfDay;
    }

    public void setTimeOfDay(long timeOfDay) {
        this.timeOfDay = timeOfDay;
    }
}
