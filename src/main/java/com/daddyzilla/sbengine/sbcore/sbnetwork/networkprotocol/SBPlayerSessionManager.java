package com.daddyzilla.sbengine.sbcore.sbnetwork.networkprotocol;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages active player sessions, including position, rotation, gamemode, and more.
 */
public class SBPlayerSessionManager {

    private static final SBPlayerSessionManager instance = new SBPlayerSessionManager();

    public static SBPlayerSessionManager getInstance() {
        return instance;
    }

    private final Map<UUID, SBPlayerSession> sessionMap = new ConcurrentHashMap<>();

    public SBPlayerSessionManager() {
        System.out.println("[SBPlayerSessionManager] Initialized");
    }

    public void createSession(UUID uuid) {
        if (sessionMap.containsKey(uuid)) {
            System.out.println("[SBPlayerSessionManager] Session already exists for: " + uuid);
        } else {
            sessionMap.put(uuid, new SBPlayerSession(uuid));
            System.out.println("[SBPlayerSessionManager] Created session for: " + uuid);
        }
    }

    public SBPlayerSession get(UUID uuid) {
        SBPlayerSession session = sessionMap.get(uuid);
        if (session == null) {
            System.out.println("[SBPlayerSessionManager] No session found for: " + uuid);
        }
        return session;
    }

    public SBPlayerSession getOrCreate(UUID uuid) {
        boolean exists = sessionMap.containsKey(uuid);
        SBPlayerSession session = sessionMap.computeIfAbsent(uuid, SBPlayerSession::new);
        if (!exists) {
            System.out.println("[SBPlayerSessionManager] Created session on demand for: " + uuid);
        }
        return session;
    }

    public void setPhase(UUID uuid, SBProtocolState phase) {
        SBPlayerSession session = sessionMap.get(uuid);
        if (session != null) {
            session.setPhase(phase);
            System.out.println("[SBPlayerSessionManager] Set phase " + phase + " for player: " + uuid);
        } else {
            System.out.println("[SBPlayerSessionManager] Cannot set phase. No session found for: " + uuid);
        }
    }

    public void setUsername(UUID uuid, String username) {
        SBPlayerSession session = sessionMap.get(uuid);
        if (session != null) {
            session.setUsername(username);
            System.out.println("[SBPlayerSessionManager] Set username '" + username + "' for player: " + uuid);
        }
    }

    public void setEncrypted(UUID uuid, boolean encrypted) {
        SBPlayerSession session = sessionMap.get(uuid);
        if (session != null) {
            session.setEncrypted(encrypted);
            System.out.println("[SBPlayerSessionManager] Set encryption " + encrypted + " for: " + uuid);
        }
    }

    public void setCompression(UUID uuid, int threshold) {
        SBPlayerSession session = sessionMap.get(uuid);
        if (session != null) {
            session.setCompressionThreshold(threshold);
            System.out.println("[SBPlayerSessionManager] Set compression threshold " + threshold + " for: " + uuid);
        }
    }

    public void removeSession(UUID uuid) {
        sessionMap.remove(uuid);
        System.out.println("[SBPlayerSessionManager] Removed session for: " + uuid);
    }

    public boolean isOnline(UUID uuid) {
        boolean online = sessionMap.containsKey(uuid);
        System.out.println("[SBPlayerSessionManager] Is player online (" + uuid + "): " + online);
        return online;
    }

    public int getOnlineCount() {
        int count = sessionMap.size();
        System.out.println("[SBPlayerSessionManager] Online count: " + count);
        return count;
    }

    public void updatePosition(UUID uuid, double x, double y, double z, float yaw, float pitch, boolean onGround) {
        SBPlayerSession session = sessionMap.get(uuid);
        if (session != null) {
            session.setPosition(x, y, z);
            session.setRotation(yaw, pitch);
            session.setOnGround(onGround);
            System.out.printf("[SBPlayerSessionManager] Updated position for %s: (%.2f, %.2f, %.2f), Yaw=%.2f, Pitch=%.2f, OnGround=%b%n",
                    uuid, x, y, z, yaw, pitch, onGround);
        } else {
            System.out.println("[SBPlayerSessionManager] Cannot update position. No session found for: " + uuid);
        }
    }

    public void updateLook(UUID uuid, float yaw, float pitch, boolean onGround) {
        SBPlayerSession session = sessionMap.get(uuid);
        if (session != null) {
            session.setRotation(yaw, pitch);
            session.setOnGround(onGround);
            System.out.printf("[SBPlayerSessionManager] Updated look for %s: Yaw=%.2f, Pitch=%.2f, OnGround=%b%n",
                    uuid, yaw, pitch, onGround);
        } else {
            System.out.println("[SBPlayerSessionManager] Cannot update look. No session found for: " + uuid);
        }
    }

    public void setGamemode(UUID uuid, byte gamemode) {
        SBPlayerSession session = sessionMap.get(uuid);
        if (session != null) {
            session.setGamemode(gamemode);
            System.out.printf("[SBPlayerSessionManager] Set gamemode %d for player: %s%n", gamemode, uuid);
        } else {
            System.out.println("[SBPlayerSessionManager] Cannot set gamemode. No session found for: " + uuid);
        }
    }
}
