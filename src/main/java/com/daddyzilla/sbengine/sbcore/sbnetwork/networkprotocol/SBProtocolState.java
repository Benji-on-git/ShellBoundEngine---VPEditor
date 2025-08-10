package com.daddyzilla.sbengine.sbcore.sbnetwork.networkprotocol;

/**
 * Represents the current protocol state of a network connection in SBEngine.
 */
public enum SBProtocolState {
    
    HANDSHAKE,     // Initial connection phase: version and server handshake
    STATUS,        // Client querying server info (e.g., ping or MOTD)
    LOGIN,         // Authentication phase before entering game
    JOIN,          // Player has authenticated and is joining the world
    PLAY,          // Active gameplay state after joining
    DISCONNECTED   // Final state: client has disconnected or been kicked
}
