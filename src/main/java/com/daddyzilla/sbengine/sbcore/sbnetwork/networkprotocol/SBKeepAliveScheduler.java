package com.daddyzilla.sbengine.sbcore.sbnetwork.networkprotocol;

import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork.BedrockClientConnection;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork.BedrockNetworkManagerImpl;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksniffregistry.BedrockSniffedPacketRegistry;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bsniff.bedrocksnifftypes.BedrockSniffedPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.keepalive.CommonServerKeepAlivePacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jnetwork.JavaClientConnection;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javakeepaliveadapters.JavaServerKeepAliveAdpt;

/**
 * Periodically sends KeepAlive packets to all connected players.
 */
public class SBKeepAliveScheduler implements Runnable {

    private static final long KEEPALIVE_INTERVAL_MS = 10_000;

    @Override
    public void run() {
        System.out.println("[SBKeepAliveScheduler] Started KeepAlive loop.");

        while (true) {
            for (SBConnection conn : SBCentralConnectionRegistry.getAllConnections()) {
                try {
                    UUID playerId = conn.getPlayerId();
                    long keepAliveId = System.currentTimeMillis();

                    if (conn instanceof JavaClientConnection javaConn) {
                        javaConn.setLastKeepAliveId(keepAliveId);
                        javaConn.setLastKeepAliveSentTime(System.currentTimeMillis());

                        CommonServerKeepAlivePacket packet = new CommonServerKeepAlivePacket();
                        packet.setId(keepAliveId);

                        SBCentralPacketDispatch.getInstance().sendPacket(playerId, new JavaServerKeepAliveAdpt(packet));
                    } else if (conn instanceof BedrockClientConnection) {
                        BedrockSniffedPacket packet = BedrockSniffedPacketRegistry.getInstance().get("keep_alive");
                        if (packet != null) {
                            packet.setField("pingId", keepAliveId);
                            BedrockNetworkManagerImpl.sendTo(playerId, packet);
                        } else {
                            System.err.println("[SBKeepAliveScheduler] Missing 'keep_alive' packet in BedrockSniffedPacketRegistry.");
                        }
                    }

                } catch (Exception e) {
                    System.err.println("[SBKeepAliveScheduler] Error while sending KeepAlive to player " + conn.getPlayerId() + ": " + e.getMessage());
                    e.printStackTrace();
                }
            }

            try {
                Thread.sleep(KEEPALIVE_INTERVAL_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt(); // Respect interruption
                break;
            }
        }
    }
}
