package com.daddyzilla.sbengine.sbcore.services.sbtools.sbdeserializers.nbt;

import java.io.DataInput;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.nbttagsdata.*;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.nbttagslogic.*;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.NBTTagInterface;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbtype.TagType;

public class NBTReader {
    private final DataInput input;

    public NBTReader(DataInput input) {
        this.input = input;
    }

    public NBTTagInterface readTag() throws IOException {
        byte type = input.readByte();
        if (type == TagType.END.getId()) {
            return null; // End tag
        }

        String name = readNBTString();

        try {
            NBTTagInterface tag = readPayload(type);
            tag.setName(name);
            return tag;
        } catch (IOException e) {
            System.err.println("❌ Error reading tag '" + name + "' (type: " + type + ")");
            throw e;
        }
    }

    private NBTTagInterface readPayload(byte type) throws IOException {
        switch (type) {
            case 1: return new ByteTagLogic(new ByteTagData(input.readByte()));
            case 2: return new ShortTagLogic(new ShortTagData(input.readShort()));
            case 3: return new IntTagLogic(new IntTagData(input.readInt()));
            case 4: return new LongTagLogic(new LongTagData(input.readLong()));
            case 5: return new FloatTagLogic(new FloatTagData(input.readFloat()));
            case 6: return new DoubleTagLogic(new DoubleTagData(input.readDouble()));
            case 7: {
                int length = input.readInt();
                byte[] bytes = new byte[length];
                input.readFully(bytes);
                return new ByteArrayTagLogic(new ByteArrayTagData(bytes));
            }
            case 8: return new StringTagLogic(new StringTagData(readNBTString()));
            case 9: {
                byte elemType = input.readByte();
                int length = input.readInt();
                ListTagLogic listTag = new ListTagLogic(new ListTagData());
                listTag.setElementType(elemType);
                for (int i = 0; i < length; i++) {
                    listTag.add(readPayload(elemType));
                }
                return listTag;
            }
            case 10: {
                CompoundTagLogic compoundTag = new CompoundTagLogic(new CompoundTagData());
                while (true) {
                    NBTTagInterface childTag = readTag();
                    if (childTag == null) break;
                    compoundTag.put(childTag.getName(), childTag);
                }
                return compoundTag;
            }
            case 11: {
                int length = input.readInt();
                long[] longs = new long[length];
                for (int i = 0; i < length; i++) {
                    longs[i] = input.readLong();
                }
                return new LongArrayTagLogic(new LongArrayTagData(longs));
            }
            default: {
                System.err.println("⚠ Unknown tag type encountered: " + type);
                throw new IOException("Unknown tag type: " + type);
            }
        }
    }

    private String readNBTString() throws IOException {
        int length = input.readUnsignedShort(); // 2-byte prefix
        byte[] bytes = new byte[length];
        input.readFully(bytes);
        return new String(bytes, StandardCharsets.UTF_8);
    }

    public static CompoundTagLogic readCompoundFromFile(File file) throws IOException {
        try (FileInputStream fis = new FileInputStream(file);
             DataInputStream dis = new DataInputStream(fis)) {
            NBTReader reader = new NBTReader(dis);
            NBTTagInterface tag = reader.readTag();
            if (tag instanceof CompoundTagLogic compound) {
                return compound;
            }
            throw new IOException("Root tag is not a compound tag.");
        }
    }
}
