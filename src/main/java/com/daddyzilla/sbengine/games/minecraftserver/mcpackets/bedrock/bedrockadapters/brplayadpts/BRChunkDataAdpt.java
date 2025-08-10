package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrockadapters.brplayadpts;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.bedrock.bedrocknetwork.BedrockPacketAdapter;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.world.CommonChunkBuilder;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.world.CommonChunkData;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.specificphases.brspecific.BRChunkDataPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.specificphases.brspecific.BRChunkEncoder;

public class BRChunkDataAdpt implements BedrockPacketAdapter<BRChunkDataPacket> {

    private final BRChunkDataPacket packet;

    // Default constructor — test chunk at (0,0)
    public BRChunkDataAdpt() {
        this(0, 0);
    }

    // Constructor using shared CommonChunkData
    public BRChunkDataAdpt(int chunkX, int chunkZ) {
        CommonChunkData shared = CommonChunkBuilder.generateFlatChunk(chunkX, chunkZ);
        byte[] encoded = BRChunkEncoder.encode(shared);

        this.packet = new BRChunkDataPacket(chunkX, chunkZ, encoded);
        this.packet.setFullChunk(true);
        this.packet.setChunkData(shared);
    }

    // Constructor from existing Bedrock-native packet
    public BRChunkDataAdpt(BRChunkDataPacket packet) {
        this.packet = packet;
    }

    // Static builder from CommonChunkData (preferred method)
    public static BRChunkDataAdpt fromCommon(CommonChunkData data) {
        byte[] encoded = BRChunkEncoder.encode(data);
        BRChunkDataPacket built = new BRChunkDataPacket(data.getChunkX(), data.getChunkZ(), encoded);
        built.setFullChunk(true);
        built.setChunkData(data);
        return new BRChunkDataAdpt(built);
    }

    @Override
    public void read(DataInputStream in) {
        // Serverbound chunk reads not needed
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        out.writeByte(getPacketId());
        packet.encode(out);
    }

    @Override
    public byte[] toBytes() throws IOException {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             DataOutputStream dos = new DataOutputStream(baos)) {
            write(dos);
            return baos.toByteArray();
        }
    }

    @Override
    public void handle(UUID playerId) {
        System.out.printf("[BRChunkDataAdpt] Sent chunk (%d, %d) to %s%n",
                packet.getChunkX(), packet.getChunkZ(), playerId);
    }

    @Override
    public BRChunkDataPacket getPacket() {
        return packet;
    }

    public int getPacketId() {
        return 0x3A; // Bedrock chunk data packet ID (static for now)
    }
}
