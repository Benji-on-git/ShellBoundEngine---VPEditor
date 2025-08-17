package com.daddyzilla.sbengine.sbcore.services.sbtools.sbconvertertools;

import java.io.File;

import com.daddyzilla.sbengine.sbcore.services.sbtools.sbconverters.NBTJsonFileConverter;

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
