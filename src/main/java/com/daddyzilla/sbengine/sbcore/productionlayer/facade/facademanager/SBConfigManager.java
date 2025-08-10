package com.daddyzilla.sbengine.sbcore.productionlayer.facade.facademanager;

import java.io.File;
import java.util.Map;
import java.util.Set;

import com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbconfiglogic.SBConfigLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.lists.listslogic.SBConfigListLogic;

public class SBConfigManager implements SBMethodResolver {

    private final SBConfigListLogic configListLogic;

    public SBConfigManager(File baseFolder) {
        this.configListLogic = new SBConfigListLogic(baseFolder);
    }

    public void loadConfig(String name) {
        configListLogic.loadConfig(name);
    }

    public void loadConfig(String name, String customFilename) {
        configListLogic.loadConfig(name, customFilename);
    }

    public SBConfigLogic getConfigLogic(String name) {
        return configListLogic.getConfigLogic(name);
    }

    public void saveAll() {
        configListLogic.saveAll();
    }

    public void reloadAll() {
        configListLogic.reloadAll();
    }

    // === SBMethodResolver Implementation ===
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
