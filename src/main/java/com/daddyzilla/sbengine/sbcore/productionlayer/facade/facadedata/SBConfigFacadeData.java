package com.daddyzilla.sbengine.sbcore.productionlayer.facade.facadedata;

import java.io.File;

import com.daddyzilla.sbengine.sbcore.productionlayer.lists.listsdata.SBConfigListData;

public class SBConfigFacadeData {

    private final SBConfigListData configListData;

    public SBConfigFacadeData(File baseFolder) {
        this.configListData = new SBConfigListData(baseFolder);
    }

    public SBConfigListData getConfigListData() {
        return configListData;
    }
}
