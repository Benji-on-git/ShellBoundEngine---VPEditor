package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork;

import java.net.InetSocketAddress;
import java.util.Collection;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class BedrockSessionManager {
    private final ConcurrentMap<InetSocketAddress, UUID> addressToUUID = new ConcurrentHashMap<>();
    private final ConcurrentMap<UUID, InetSocketAddress> uuidToAddress = new ConcurrentHashMap<>();

    public void registerSession(UUID uuid, InetSocketAddress address) {
        addressToUUID.put(address, uuid);
        uuidToAddress.put(uuid, address);
    }

    public UUID getUUID(InetSocketAddress address) {
        return addressToUUID.get(address);
    }

    public InetSocketAddress getAddress(UUID uuid) {
        return uuidToAddress.get(uuid);
    }

    public void removeSession(UUID uuid) {
        InetSocketAddress address = uuidToAddress.remove(uuid);
        if (address != null) {
            addressToUUID.remove(address);
        }
    }

    public void removeSession(InetSocketAddress address) {
        UUID uuid = addressToUUID.remove(address);
        if (uuid != null) {
            uuidToAddress.remove(uuid);
        }
    }

    public Collection<UUID> getAllUUIDs() {
        return uuidToAddress.keySet();
    }
}