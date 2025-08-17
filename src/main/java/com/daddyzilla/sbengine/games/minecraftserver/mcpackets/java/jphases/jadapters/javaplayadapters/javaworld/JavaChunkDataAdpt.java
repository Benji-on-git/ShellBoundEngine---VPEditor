package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaworld;

import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.world.CommonChunkBuilder;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.world.CommonChunkData;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.world.CommonChunkManager;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javaplaypackets.javaworldpackets.JavaChunkDataPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javaplaypackets.javaworldpackets.JavaChunkDecoder;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jpackets.javaplaypackets.javaworldpackets.JavaChunkEncoder;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.UUID;

public class JavaChunkDataAdpt extends JavaPacketAdapter<JavaChunkDataPacket> {

    private static CommonChunkManager chunkManager;

    public static void setChunkManager(CommonChunkManager manager) {
        chunkManager = manager;
    }

    public JavaChunkDataAdpt() {
        super(new JavaChunkDataPacket(0, 0));
    }

    public JavaChunkDataAdpt(int chunkX, int chunkZ) {
        super(new JavaChunkDataPacket(chunkX, chunkZ));
    }

    // New constructor that takes prebuilt chunk data
    public JavaChunkDataAdpt(int chunkX, int chunkZ, CommonChunkData chunkData) {
        super(new JavaChunkDataPacket(chunkX, chunkZ));
        this.core.setChunkData(chunkData);
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        int chunkX = in.readInt();
        int chunkZ = in.readInt();
        boolean fullChunk = in.readBoolean();
        int sectionCount = VarIntUtils.readVarInt(in);

        int heightmapLength = VarIntUtils.readVarInt(in);
        byte[] heightmapNBT = new byte[heightmapLength];
        in.readFully(heightmapNBT);

        byte[] sectionData = null;
        if (sectionCount > 0) {
            int sectionLength = VarIntUtils.readVarInt(in);
            sectionData = new byte[sectionLength];
            in.readFully(sectionData);
        }

        int blockEntityCount = VarIntUtils.readVarInt(in);
        for (int i = 0; i < blockEntityCount; i++) {
            // Skip block entity data for now
        }

        CommonChunkData decoded = (sectionData != null)
                ? JavaChunkDecoder.decodeChunkSection(sectionData, chunkX, chunkZ)
                : CommonChunkBuilder.generateFlatChunk(chunkX, chunkZ);

        core.setChunkX(chunkX);
        core.setChunkZ(chunkZ);
        core.setFullChunk(fullChunk);
        core.setChunkData(decoded);

        System.out.println("[JavaChunkDataAdpt] Read chunk (" + chunkX + ", " + chunkZ + "), full=" + fullChunk +
                ", sections=" + sectionCount + ", heightmapLen=" + heightmapLength +
                ", blockEntities=" + blockEntityCount);
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        int chunkX = core.getChunkX();
        int chunkZ = core.getChunkZ();
        boolean fullChunk = core.isFullChunk();

        CommonChunkData common = (chunkManager != null)
                ? chunkManager.generateChunk(chunkX, chunkZ)
                : CommonChunkBuilder.generateFlatChunk(chunkX, chunkZ);

        out.writeInt(chunkX);
        out.writeInt(chunkZ);
        out.writeBoolean(fullChunk);
        VarIntUtils.writeVarInt(out, 1); // One section

        byte[] heightmapNBT = JavaChunkEncoder.encodeHeightmapAsNBT(common);
        VarIntUtils.writeVarInt(out, heightmapNBT.length);
        out.write(heightmapNBT);

        byte[] sectionData = JavaChunkEncoder.encodeChunkSection(common);
        VarIntUtils.writeVarInt(out, sectionData.length);
        out.write(sectionData);

        VarIntUtils.writeVarInt(out, 0); // No block entities

        System.out.println("[JavaChunkDataAdpt] Wrote chunk (" + chunkX + ", " + chunkZ + "), full=" + fullChunk +
                ", sectionLen=" + sectionData.length + ", heightmapLen=" + heightmapNBT.length);
    }

    @Override
    public void handle(UUID uuid) {
        System.out.println("[JavaChunkDataAdpt] handle() not implemented for " + uuid);
    }
}
