package com.daddyzilla.sbengine.sbcore.services.sbtools.sbdeserializers.nbt;

import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.nbttagslogic.*;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryInterface.NBTTagInterface;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbtype.TagType;

import java.io.DataOutput;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;

public class NBTWriter {
    private final DataOutput output;

    public NBTWriter(DataOutput output) {
        this.output = output;
    }

    public void writeTag(NBTTagInterface tag) throws IOException {
        if (tag == null) throw new IOException("Cannot write null tag");

        byte typeId = tag.getTypeId();
        output.writeByte(typeId);

        // The END tag has no name or payload
        if (typeId == TagType.END.getId()) {
            return;
        }

        output.writeUTF(tag.getName() != null ? tag.getName() : "");
        writePayload(tag);
    }

    private void writePayload(NBTTagInterface tag) throws IOException {
        switch (tag.getTypeId()) {
            case 1 -> output.writeByte(((ByteTagLogic) tag).getValue());
            case 2 -> output.writeShort(((ShortTagLogic) tag).getValue());
            case 3 -> output.writeInt(((IntTagLogic) tag).getValue());
            case 4 -> output.writeLong(((LongTagLogic) tag).getValue());
            case 5 -> output.writeFloat(((FloatTagLogic) tag).getValue());
            case 6 -> output.writeDouble(((DoubleTagLogic) tag).getValue());
            case 7 -> {
                byte[] bytes = ((ByteArrayTagLogic) tag).getValue();
                output.writeInt(bytes.length);
                output.write(bytes);
            }
            case 8 -> output.writeUTF(((StringTagLogic) tag).getValue());
            case 9 -> {
                ListTagLogic listTag = (ListTagLogic) tag;
                output.writeByte(listTag.getElementType());
                List<NBTTagInterface> elements = listTag.getElements();
                output.writeInt(elements.size());
                for (NBTTagInterface element : elements) {
                    writePayload(element);
                }
            }
            case 10 -> {
                CompoundTagLogic compoundTag = (CompoundTagLogic) tag;
                for (Map.Entry<String, NBTTagInterface> entry : compoundTag.getValue().entrySet()) {
                    writeTag(entry.getValue());
                }
                output.writeByte(TagType.END.getId()); // End tag
            }
            case 11 -> {
                long[] longs = ((LongArrayTagLogic) tag).getValue();
                output.writeInt(longs.length);
                for (long l : longs) {
                    output.writeLong(l);
                }
            }
            default -> throw new IOException("Unknown tag type: " + tag.getTypeId());
        }
    }

    // NEW: Write a compound tag to a file (matching NBTReader.readCompoundFromFile)
    public static void writeCompoundToFile(File file, CompoundTagLogic compound) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(file);
             DataOutputStream dos = new DataOutputStream(fos)) {
            NBTWriter writer = new NBTWriter(dos);
            writer.writeTag(compound);
        }
    }
}
