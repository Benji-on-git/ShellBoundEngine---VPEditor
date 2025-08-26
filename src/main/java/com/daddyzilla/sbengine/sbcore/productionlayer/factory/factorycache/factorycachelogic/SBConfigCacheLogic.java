package com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachelogic;

import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.*;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbconfiglogic.SBConfigLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonElementLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonObjectLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachedata.SBConfigCacheData;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.PersistentInterface;
import com.daddyzilla.sbengine.sbcore.services.sbtools.deserializers.json.*;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.cachelogic.PersistentCacheLogic;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Set;

public class SBConfigCacheLogic implements PersistentCacheLogic<SBConfigLogic> {

    private final SBConfigCacheData data;
    private final File cacheFile;

    public SBConfigCacheLogic(SBConfigCacheData data, File cacheFile) {
        this.data = data;
        this.cacheFile = cacheFile;
        loadFromFile(cacheFile);
    }

    @Override
    public SBConfigLogic get(String key) {
        return data.getCache().get(key.toLowerCase());
    }

    @Override
    public void put(String key, SBConfigLogic value) {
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
    public SBConfigLogic getOrCreate(String key) {
    return data.getCache().computeIfAbsent(key.toLowerCase(), __unused -> new SBConfigLogic());
    }

    @Override
    public Set<String> getAllKeys() {
        return data.getCache().keySet();
    }

    @Override
    public SBConfigLogic fromJson(SBJsonElementLogic json) {
    if (json instanceof SBJsonObjectLogic objectLogic) {
        SBConfigLogic logic = new SBConfigLogic();
        logic.getData().setRootData(objectLogic.getData());
        logic.loadFromData(objectLogic.getData());
        return logic;
    }
    throw new IllegalArgumentException("Invalid JSON type for SBConfigLogic");
}


    @Override
    public void saveToFile(File file) {
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            StringBuilder sb = new StringBuilder("{");
            boolean first = true;
            for (Map.Entry<String, SBConfigLogic> entry : data.getCache().entrySet()) {
                if (!first) sb.append(",");
                sb.append("\"").append(entry.getKey()).append("\":")
                  .append(entry.getValue().getRootLogic().toJsonString());
                first = false;
            }
            sb.append("}");
            writer.write(sb.toString());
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
                    if (entry.getValue() instanceof SBJsonObjectData jsonData) {
                        SBConfigLogic logic = new SBConfigLogic();
                        logic.getData().setRootData(jsonData);
                        logic.loadFromData(jsonData);
                        data.getCache().put(entry.getKey().toLowerCase(), logic);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public PersistentInterface<SBConfigLogic> getData() {
    throw new UnsupportedOperationException("SBConfigCacheData does not implement PersistentInterface");
    }
}

