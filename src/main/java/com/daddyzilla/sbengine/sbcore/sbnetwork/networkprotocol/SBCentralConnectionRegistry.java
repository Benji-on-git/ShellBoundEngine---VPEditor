package com.daddyzilla.sbengine.sbcore.sbnetwork.networkprotocol;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork.BedrockNetworkManagerImpl;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jnetwork.JavaNetworkManagerImpl;

public class SBCentralConnectionRegistry {

    public static Collection<SBConnection> getAllConnections() {
        List<SBConnection> result = new ArrayList<>();
        result.addAll(JavaNetworkManagerImpl.getInstance().getAllConnections());
        result.addAll(BedrockNetworkManagerImpl.getInstance().getAllConnections());
        return result;
    }
}
