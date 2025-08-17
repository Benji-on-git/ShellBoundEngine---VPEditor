package com.daddyzilla.sbengine.sbcore.services.sbchat;

import java.util.UUID;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.function.BiConsumer;

/**
 * Core ChatManager for handling cross-protocol chat.
 */
public class ChatManager {

    // Registered listeners to send messages to players (UUID, message)
    private final CopyOnWriteArraySet<BiConsumer<UUID, String>> messageListeners = new CopyOnWriteArraySet<>();

    /**
     * Broadcasts a chat message to all registered listeners.
     * @param senderName Name of the sender
     * @param message The chat message text
     */
    public void broadcastMessage(String senderName, String message) {
        String formatted = formatMessage(senderName, message);
        for (BiConsumer<UUID, String> listener : messageListeners) {
            // Pass null UUID to indicate broadcast to all
            listener.accept(null, formatted);
        }
    }

    /**
     * Sends a private message to a specific player.
     * @param playerId UUID of the player
     * @param message Message text
     */
    public void sendMessageToPlayer(UUID playerId, String message) {
        for (BiConsumer<UUID, String> listener : messageListeners) {
            listener.accept(playerId, message);
        }
    }

    /**
     * Registers a listener to receive chat messages.
     * Listener is called with UUID (or null for broadcast) and message string.
     */
    public void registerListener(BiConsumer<UUID, String> listener) {
        messageListeners.add(listener);
    }

    /**
     * Unregisters a chat message listener.
     */
    public void unregisterListener(BiConsumer<UUID, String> listener) {
        messageListeners.remove(listener);
    }

    /**
     * Formats the chat message with a sender prefix.
     */
    private String formatMessage(String senderName, String message) {
        return "<" + senderName + "> " + message;
    }
}
