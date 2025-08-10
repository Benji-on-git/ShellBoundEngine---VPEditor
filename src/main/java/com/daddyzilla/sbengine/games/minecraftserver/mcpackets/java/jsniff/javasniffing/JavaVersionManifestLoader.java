package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jsniff.javasniffing;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class JavaVersionManifestLoader {

    private final Map<Integer, File> protocolIdToJar = new HashMap<>();

    public JavaVersionManifestLoader(File jarDirectory) {
        loadManifest(jarDirectory);
    }

    private void loadManifest(File dir) {
        // TODO: Scan /jars/java and match protocolId → jar filename
        // This could be prebuilt from an editable manifest file
    }

    public File getJarForProtocol(int protocolId) {
        return protocolIdToJar.get(protocolId);
    }
}
