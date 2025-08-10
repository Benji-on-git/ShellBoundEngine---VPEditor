package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bversion.bmanifest;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Manifest of all available Bedrock server JARs mapped by protocol version.
 * Each protocol ID maps to a JAR file on disk.
 */
public class BedrockVersionManifest {

    private final Map<String, File> protocolIdToJarFile = new HashMap<>();

    public void register(String protocolId, File jarFile) {
        protocolIdToJarFile.put(protocolId, jarFile);
    }

    public boolean contains(String protocolId) {
        return protocolIdToJarFile.containsKey(protocolId);
    }

    public File getJarFile(String protocolId) {
        return protocolIdToJarFile.get(protocolId);
    }

    public Set<String> getAllProtocolIds() {
        return protocolIdToJarFile.keySet();
    }

    public Map<String, File> getAllEntries() {
        return protocolIdToJarFile;
    }

    @Override
    public String toString() {
        return "BedrockVersionManifest{" +
                "protocolIdToJarFile=" + protocolIdToJarFile +
                '}';
    }
}
