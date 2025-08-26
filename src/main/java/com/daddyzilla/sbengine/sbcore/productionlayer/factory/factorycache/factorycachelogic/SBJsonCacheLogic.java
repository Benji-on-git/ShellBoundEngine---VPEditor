package com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachelogic;

import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.*;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.*;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.cachelogic.PersistentCacheLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachedata.SBJsonCacheData;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.PersistentInterface;
import com.daddyzilla.sbengine.sbcore.services.sbtools.deserializers.json.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Set;

public class SBJsonCacheLogic implements PersistentCacheLogic<SBJsonObjectLogic> {

    private final SBJsonCacheData data;
    private final File cacheFile;

    public SBJsonCacheLogic(SBJsonCacheData data, File cacheFile) {
        this.data = data;
        this.cacheFile = cacheFile;
        loadFromFile(cacheFile);
    }

    @Override
    public SBJsonObjectLogic get(String key) {
        return data.getCache().get(key.toLowerCase());
    }

    @Override
    public void put(String key, SBJsonObjectLogic value) {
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
    public SBJsonObjectLogic getOrCreate(String key) {
        return data.getCache().computeIfAbsent(key.toLowerCase(), __unused -> new SBJsonObjectLogic(new SBJsonObjectData()));
    }

    @Override
    public Set<String> getAllKeys() {
        return data.getCache().keySet();
    }

    @Override
    public SBJsonObjectLogic fromJson(SBJsonElementLogic json) {
        if (json instanceof SBJsonObjectLogic objLogic) {
            return objLogic;
        }
        throw new IllegalArgumentException("Invalid JSON element for SBJsonObjectLogic");
    }

    @Override
    public void saveToFile(File file) {
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            StringBuilder sb = new StringBuilder("{");
            boolean first = true;
            for (Map.Entry<String, SBJsonObjectLogic> entry : data.getCache().entrySet()) {
                if (!first) sb.append(",");
                sb.append("\"").append(entry.getKey()).append("\":").append(entry.getValue().toJsonString());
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
            SBJsonElementData element = parser.parse();

            if (element instanceof SBJsonObjectData root) {
                for (Map.Entry<String, SBJsonElementData> entry : root.getMembers().entrySet()) {
                    if (entry.getValue() instanceof SBJsonObjectData jsonData) {
                        SBJsonObjectLogic logic = new SBJsonObjectLogic(jsonData);
                        data.getCache().put(entry.getKey().toLowerCase(), logic);
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public PersistentInterface<SBJsonObjectLogic> getData() {
        throw new UnsupportedOperationException("SBJsonCacheData does not implement PersistentInterface");
    }
}

