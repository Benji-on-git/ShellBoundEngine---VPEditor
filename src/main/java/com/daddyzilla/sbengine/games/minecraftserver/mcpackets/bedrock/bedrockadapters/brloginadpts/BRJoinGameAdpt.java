package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrockadapters.brloginadpts;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrockadapters.brplayadpts.movement.BRMovePlayerAdpt;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork.BedrockNetworkManagerImpl;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork.BedrockPacketAdapter;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.world.CommonChunkBuilder;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.world.CommonChunkData;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.specificphases.brspecific.BRChunkEncoder;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.specificphases.brspecific.BRStartGamePacket;
import com.daddyzilla.sbengine.sbcore.sbnetwork.networkprotocol.SBProtocolState;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.util.UUID;

/**
 * Bedrock adapter for sending the StartGame packet and transitioning the client to the play state.
 */
public class BRJoinGameAdpt implements BedrockPacketAdapter<BRStartGamePacket> {

    private final BRStartGamePacket packet;

    public BRJoinGameAdpt() {
        this.packet = new BRStartGamePacket();
    }

    public BRJoinGameAdpt(BRStartGamePacket packet) {
        this.packet = packet;
    }

    @Override
    public void read(DataInputStream in) {
        // Serverbound not supported for this packet
    }

    @Override
    public void write(DataOutputStream out) {
        try {
            out.writeByte(getPacketId());
            packet.write(out);
        } catch (Exception e) {
            throw new RuntimeException("Failed to write BRStartGamePacket", e);
        }
    }

    @Override
    public byte[] toBytes() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(baos);
        write(dos);
        return baos.toByteArray();
    }

    @Override
    public void handle(UUID playerId) {
        System.out.printf("[BRJoinGameAdpt] StartGame sent to %s (dim: 0, pos: %.1f %.1f %.1f)%n",
                playerId, packet.getX(), packet.getY(), packet.getZ());

        // Set Bedrock player's protocol state to PLAY
        BedrockNetworkManagerImpl.getInstance().setProtocolState(playerId, SBProtocolState.PLAY);

        // Send the first chunk at (0, 0)
        CommonChunkData chunk = CommonChunkBuilder.generateFlatChunk(0, 0);
        byte[] encoded = BRChunkEncoder.encode(chunk);
        BedrockNetworkManagerImpl.getInstance().sendPacket(playerId, encoded);
        System.out.println("[BRJoinGameAdpt] Sent initial chunk (0, 0) to " + playerId);

        // Send MovePlayer packet using shared structure
        BRMovePlayerAdpt movePlayerAdpt = new BRMovePlayerAdpt(
            playerId, 0.5, 65, 0.5, 0f, 0f, true
        );
        BedrockNetworkManagerImpl.getInstance().sendPacket(playerId, movePlayerAdpt.toBytes());
        System.out.println("[BRJoinGameAdpt] Sent MovePlayer to " + playerId);
    }

    @Override
    public BRStartGamePacket getPacket() {
        return packet;
    }

    @Override
    public int getPacketId() {
        return 0x26; // Bedrock StartGame packet ID
    }
}
