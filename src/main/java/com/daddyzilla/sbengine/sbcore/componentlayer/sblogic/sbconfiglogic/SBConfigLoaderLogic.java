/**
 * ===============================================================
 *  SBEngine - SBConfigLoaderLogic
 * ===============================================================
 *  Layer: Component (Logic) — SBConfig
 *
 *  Purpose
 *  -------
 *  • Provides logic for loading SBConfig files from disk.
 *  • Supports merging user configs with default values.
 *
 *  Responsibilities
 *  ----------------
 *  • Wraps {@link SBConfigLoaderData}.
 *  • Loads raw configs into {@link SBConfigLogic}.
 *  • Optionally merges with a JSON defaults stream.
 *  • Ensures missing keys are filled with defaults without overwriting.
 *
 *  Usage
 *  -----
 *  <pre>{@code
 *  SBConfigLoaderLogic loader = new SBConfigLoaderLogic(loaderData);
 *  SBConfigLogic config = loader.loadWithDefaults();
 *  }</pre>
 *
 *  Notes
 *  -----
 *  • Uses {@link SBJsonUtils} for JSON parsing.
 *  • mergeDefaults() is recursive for nested objects.
 * ===============================================================
 */

package com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbconfiglogic;

import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbconfigdata.SBConfigLoaderData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonObjectLogic;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.SBJsonUtils;

import java.io.InputStream;

public class SBConfigLoaderLogic {

    private final SBConfigLoaderData data;

    public SBConfigLoaderLogic(SBConfigLoaderData data) {
        this.data = data;
    }

    public SBConfigLogic load() {
        return new SBConfigLogic(new com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbconfigdata.SBConfigData(data.getFile()));
    }

    public SBConfigLogic loadWithDefaults() {
        SBConfigLogic configLogic = load();
        InputStream defaultStream = data.getDefaultStream();

        if (defaultStream == null) return configLogic;

        try {
            SBJsonObjectLogic defaults = SBJsonUtils.readJson(defaultStream);
            mergeDefaults(configLogic.getRootLogic(), defaults);
            configLogic.save();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return configLogic;
    }

        private void mergeDefaults(SBJsonObjectLogic target, SBJsonObjectLogic defaults) {
        for (String key : defaults.keySet()) {
            if (!target.has(key)) {
                target.add(key, defaults.get(key));
            } else {
                var targetValue = target.get(key);
                var defaultValue = defaults.get(key);
                if (targetValue != null && defaultValue != null &&
                    targetValue.isObject() && defaultValue.isObject()) {
                    mergeDefaults(targetValue.getAsSBJsonObject(), defaultValue.getAsSBJsonObject());
                }
            }
        }
    }
}
