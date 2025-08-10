package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jsniff.javasniffing;

import java.io.File;

public class JavaSniffOrLoad {

    public void loadOrSniff(File jarFile, int protocolId) {
        // TODO: Check if metadata for this protocol ID exists
        // If not, call JavaSniffer
        boolean alreadySniffed = false; // Placeholder

        if (alreadySniffed) {
            // TODO: Load existing sniffed metadata
        } else {
            new JavaSniffer().sniff(jarFile, protocolId);
        }
    }
}
