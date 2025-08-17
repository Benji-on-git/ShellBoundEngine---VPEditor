package com.daddyzilla.sbengine.sbcore.services.sbtools.sbconverters;

import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonElementData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonObjectData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.nbttagslogic.CompoundTagLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonObjectLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryInterface.NBTTagInterface;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbdeserializers.json.SBJsonParser;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbdeserializers.nbt.NBTJsonConverter;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbdeserializers.nbt.NBTReader;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbdeserializers.nbt.NBTWriter;

import java.io.*;
import java.nio.file.Files;

public class NBTJsonFileConverter {

    // Convert NBT ➜ JSON
    public static void convertNbtToJson(File nbtFile, File jsonFile) throws IOException {
        try (DataInputStream dis = new DataInputStream(new FileInputStream(nbtFile))) {
            NBTReader reader = new NBTReader(dis);
            NBTTagInterface tag = reader.readTag();

            if (!(tag instanceof CompoundTagLogic compound)) {
                throw new IllegalStateException("NBT root must be a CompoundTagLogic");
            }

            SBJsonElementData jsonData = compound.toJson(); // Get data object
            SBJsonObjectLogic jsonLogic = new SBJsonObjectLogic((SBJsonObjectData) jsonData); // Wrap it
            String jsonString = jsonLogic.toJsonString();

            Files.writeString(jsonFile.toPath(), jsonString);
        }
    }

    // Convert JSON ➜ NBT
    public static void convertJsonToNbt(File jsonFile, File nbtFile) throws IOException {
        String content = Files.readString(jsonFile.toPath());
        SBJsonElementData jsonData = SBJsonParser.parse(content);

        NBTTagInterface tag = NBTJsonConverter.fromJson(jsonData);
        if (!(tag instanceof CompoundTagLogic compound)) {
            throw new IllegalStateException("Root tag must be a CompoundTagLogic to write to NBT");
        }

        try (DataOutputStream dos = new DataOutputStream(new FileOutputStream(nbtFile))) {
            NBTWriter writer = new NBTWriter(dos);
            writer.writeTag(compound);
        }
    }
}
