package com.daddyzilla.sbengine.sbcore.productionlayer.lists.listslogic;

import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbconfigdata.SBConfigData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbconfiglogic.SBConfigLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.universal.logic.UniversalRegistryLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryclass.SBConfigFactory;
import com.daddyzilla.sbengine.sbcore.productionlayer.lists.listsdata.SBConfigListData;

import java.io.File;
import java.util.Map;
import java.util.Set;

public class SBConfigListLogic extends UniversalRegistryLogic<SBConfigLogic, SBConfigListData> {

    private final SBConfigFactory factory;

    public SBConfigListLogic(File baseFolder) {
        super(new SBConfigListData(baseFolder));
        this.factory = new SBConfigFactory(new File(baseFolder, "sbconfig.cache.json"));
    }

    private SBConfigListData getConfigListData() {
        return getData();
    }

    public File getBaseFolder() {
        return getConfigListData().getBaseFolder();
    }

    public Map<String, SBConfigData> getConfigMap() {
        return getConfigListData().getConfigMap();
    }

    public void loadConfig(String name) {
        File file = new File(getBaseFolder(), name + ".json");
        SBConfigLogic configLogic = factory.create(file);
        getConfigMap().put(name.toLowerCase(), configLogic.getData());
    }

    public void loadConfig(String name, String customFilename) {
        File file = new File(getBaseFolder(), customFilename);
        SBConfigLogic configLogic = factory.create(file);
        getConfigMap().put(name.toLowerCase(), configLogic.getData());
    }

    public SBConfigLogic getConfigLogic(String name) {
        SBConfigData configData = getConfigMap().get(name.toLowerCase());
        return configData == null ? null : new SBConfigLogic(configData);
    }

    public void saveAll() {
        for (SBConfigData configData : getConfigMap().values()) {
            new SBConfigLogic(configData).save();
        }
    }

    public void reloadAll() {
        for (SBConfigData configData : getConfigMap().values()) {
            new SBConfigLogic(configData).load();
        }
    }

    @Override
    public Set<String> getAvailableMethods() {
        return Set.of("loadConfig", "loadConfigWithFilename", "getConfigLogic", "saveAll", "reloadAll");
    }

    @Override
    public Object invoke(String methodName, Map<String, Object> args) {
        return switch (methodName) {
            case "loadConfig" -> {
                String name = (String) args.get("name");
                loadConfig(name);
                yield null;
            }
            case "loadConfigWithFilename" -> {
                String name = (String) args.get("name");
                String filename = (String) args.get("filename");
                loadConfig(name, filename);
                yield null;
            }
            case "getConfigLogic" -> {
                String name = (String) args.get("name");
                yield getConfigLogic(name);
            }
            case "saveAll" -> {
                saveAll();
                yield null;
            }
            case "reloadAll" -> {
                reloadAll();
                yield null;
            }
            default -> throw new IllegalArgumentException("Unknown method: " + methodName);
        };
    }
}
