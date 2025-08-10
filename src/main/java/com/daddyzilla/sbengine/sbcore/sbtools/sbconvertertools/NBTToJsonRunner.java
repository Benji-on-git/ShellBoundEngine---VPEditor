package com.daddyzilla.sbengine.sbcore.sbtools.sbconvertertools;

import com.daddyzilla.sbengine.sbcore.sbtools.sbconverters.NBTJsonFileConverter;

import java.io.File;

public class NBTToJsonRunner {
    public static void main(String[] args) {
        File inputNbt = new File("C:\\Users\\benja\\OneDrive\\Desktop\\decompiled\\BedrockExtracted\\mappings\\blocks.nbt");
        File outputJson = new File("C:\\Users\\benja\\OneDrive\\Desktop\\decompiled\\NBTExtract\\blocks.json");

        try {
            NBTJsonFileConverter.convertNbtToJson(inputNbt, outputJson);
            System.out.println("✔ Conversion complete: " + outputJson.getAbsolutePath());
        } catch (Exception e) {
            System.err.println("✖ Conversion failed:");
            e.printStackTrace();
        }
    }
}
