package com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachelogic;

import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.nbttagslogic.CompoundTagLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonElementLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonObjectLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.nbttagsdata.CompoundTagData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonElementData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonObjectData;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachedata.NBTCacheData;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.NBTTagInterface;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.PersistentInterface;
import com.daddyzilla.sbengine.sbcore.services.sbtools.deserializers.json.SBJsonParser;
import com.daddyzilla.sbengine.sbcore.services.sbtools.deserializers.json.SBJsonTokenizer;
import com.daddyzilla.sbengine.sbcore.services.sbtools.deserializers.nbt.NBTJsonConverter;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.cachelogic.PersistentCacheLogic;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Set;

public class NBTCacheLogic implements PersistentCacheLogic<NBTTagInterface> {

    private final NBTCacheData data;
    private final File cacheFile;

    public NBTCacheLogic(NBTCacheData data, File cacheFile) {
        this.data = data;
        this.cacheFile = cacheFile;
        loadFromFile(cacheFile);
    }

    @Override
    public NBTTagInterface get(String key) {
        return data.getCache().get(key.toLowerCase());
    }

    @Override
    public void put(String key, NBTTagInterface value) {
        data.getCache().put(key.toLowerCase(), value);
        saveToFile(cacheFile);
    }

    @Override
    public void remove(String key) {
        data.getCache().remove(key.toLowerCase());
        saveToFile(cacheFile);
    }

    @Override
    public void clear() {
        data.getCache().clear();
        saveToFile(cacheFile);
    }

    @Override
    public boolean contains(String key) {
        return data.getCache().containsKey(key.toLowerCase());
    }

    @Override
    public NBTTagInterface getOrCreate(String key) {
        return data.getCache().computeIfAbsent(key.toLowerCase(), __unused -> new CompoundTagLogic(new CompoundTagData()));
    }

    @Override
    public NBTTagInterface fromJson(SBJsonElementLogic json) {
        return NBTJsonConverter.fromJson(json);
    }

    @Override
    public Set<String> getAllKeys() {
        return data.getCache().keySet();
    }

    @Override
    public void saveToFile(File file) {
        // Serialize cache to logic-based JSON and write to file
        SBJsonObjectData rawObj = new SBJsonObjectData();
        for (Map.Entry<String, NBTTagInterface> entry : data.getCache().entrySet()) {
            rawObj.getMembers().put(entry.getKey(), entry.getValue().toJson());
        }

        SBJsonObjectLogic jsonLogic = new SBJsonObjectLogic(rawObj);

        try {
            if (!file.getParentFile().exists()) {
                file.getParentFile().mkdirs();
            }

            try (Writer writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
                writer.write(jsonLogic.toJsonString());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    @Override
    public void loadFromFile(File file) {
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            StringBuilder jsonBuilder = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                jsonBuilder.append(line);
            }

            SBJsonParser parser = new SBJsonParser(new SBJsonTokenizer(jsonBuilder.toString()));
            SBJsonElementData elementData = parser.parse();

            if (elementData instanceof SBJsonObjectData rootData) {
                for (Map.Entry<String, SBJsonElementData> entry : rootData.getMembers().entrySet()) {
                    NBTTagInterface tag = NBTJsonConverter.fromJson(entry.getValue());
                    data.getCache().put(entry.getKey().toLowerCase(), tag);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public PersistentInterface<NBTTagInterface> getData() {
        // Return the data container
        // Or throw UnsupportedOperationException if you want to hide it
        throw new UnsupportedOperationException("NBTCacheData is data-only; use logic for persistence.");
    }
}

