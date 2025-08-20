package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jphases.jadapters.javaplayadapters.javaaction;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

import com.daddyzilla.sbengine.games.minecraftserver.mcdata.SBBlockPosition;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.commonphases.play.action.CommonBlockEntityDataPacket;
import com.daddyzilla.sbengine.games.minecraftserver.mcpackets.java.jfoundation.JavaPacketAdapter;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.NBTTagInterface;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbdeserializers.nbt.NBTReader;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbdeserializers.nbt.NBTWriter;

public class JavaBlockEntityDataAdpt extends JavaPacketAdapter<CommonBlockEntityDataPacket> {

    public JavaBlockEntityDataAdpt() {
        super(new CommonBlockEntityDataPacket());
    }

    @Override
    public void read(DataInputStream in) throws IOException {
        CommonBlockEntityDataPacket packet = getCorePacket();

        int x = in.readInt();
        int y = in.readUnsignedByte();
        int z = in.readInt();

        packet.setPosition(new SBBlockPosition(x, (short) y, z));

        // Read NBT using your NBTReader
        NBTReader nbtReader = new NBTReader(in);
        NBTTagInterface nbtData = nbtReader.readTag();
        packet.setNbtData(nbtData);
    }

    @Override
    public void write(DataOutputStream out) throws IOException {
        CommonBlockEntityDataPacket packet = getCorePacket();

        SBBlockPosition pos = packet.getPosition();
        out.writeInt(pos.getX());
        out.writeByte(pos.getY());
        out.writeInt(pos.getZ());

        // Write NBT using your NBTWriter
        NBTTagInterface nbtData = packet.getNbtData();
        if (nbtData == null) {
            // Write an empty TAG_End
            out.writeByte(0);
        } else {
            NBTWriter nbtWriter = new NBTWriter(out);
            nbtWriter.writeTag(nbtData);
        }
    }
}
