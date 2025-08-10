package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javaplaypackets.javaworldpackets;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacket;


public class JavaViewDistancePacket implements JavaPacket {

    private int viewDistance;

    public JavaViewDistancePacket() {
        // Default constructor
    }

    public JavaViewDistancePacket(int viewDistance) {
        this.viewDistance = viewDistance;
    }

    public int getViewDistance() {
        return viewDistance;
    }

    public void setViewDistance(int viewDistance) {
        this.viewDistance = viewDistance;
    }
}
