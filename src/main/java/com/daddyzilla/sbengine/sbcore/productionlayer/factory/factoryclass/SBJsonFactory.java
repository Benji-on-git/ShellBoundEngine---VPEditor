package com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryclass;

import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonElementData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonObjectData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonObjectLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryInterface.SBUniversalInterface;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachedata.SBJsonCacheData;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachelogic.SBJsonCacheLogic;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbdeserializers.json.SBJsonParser;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbdeserializers.json.SBJsonTokenizer;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

public class SBJsonFactory implements SBUniversalInterface<SBJsonObjectLogic> {

    private final SBJsonCacheLogic cache;

    public SBJsonFactory(SBJsonCacheData data, File cacheFile) {
        this.cache = new SBJsonCacheLogic(data, cacheFile);
    }

    @Override
    public SBJsonObjectLogic create(Object... args) {
        if (args.length > 0 && args[0] instanceof File file) {
            String key = file.getAbsolutePath().toLowerCase();
            if (cache.contains(key)) {
                return Objects.requireNonNull(cache.get(key));
            }

            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line.trim());
                }
            } catch (IOException e) {
                throw new RuntimeException("Failed to read JSON file: " + file, e);
            }

            try {
                SBJsonTokenizer tokenizer = new SBJsonTokenizer(sb.toString());
                SBJsonParser parser = new SBJsonParser(tokenizer);
                SBJsonElementData elementData = parser.parse();

                if (!(elementData instanceof SBJsonObjectData jsonData)) {
                    throw new IllegalArgumentException("Root JSON element is not an object in file: " + file);
                }

                SBJsonObjectLogic instance = new SBJsonObjectLogic(jsonData);
                cache.put(key, instance);
                return instance;
            } catch (IOException e) {
                throw new RuntimeException("Failed to parse JSON file: " + file, e);
            }
        }
        throw new IllegalArgumentException("SBJsonFactory requires a File argument to create SBJsonObjectLogic");
    }

    public void clearCache() {
        cache.clear();
    }
}
