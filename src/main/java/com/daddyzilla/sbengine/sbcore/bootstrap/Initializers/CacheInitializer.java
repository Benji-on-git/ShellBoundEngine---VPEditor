/**
 * ============================================================
 *  SBEngine - CacheInitializer
 * ------------------------------------------------------------
 *  Layer: Bootstrap (engine startup)
 *
 *  Purpose:
 *   • Centralized initialization of all persistent caches (Config, JSON, Type, NBT).
 *   • Creates raw cache data + file bindings.
 *   • Wraps engine-facing SB*CacheLogic in SBComponentCacheLogic<?> for plugins.
 *   • Registers caches with BridgeCacheLogic (plugin access).
 *
 *  Responsibilities:
 *   • Ensure each cache has a data holder and persistence file.
 *   • Build the appropriate logic wrapper (e.g., SBConfigCacheLogic).
 *   • Wrap that in SBComponentCacheLogic<T> for external/plugin usage.
 *   • Register the wrapped cache into BridgeCacheLogic under a stable name.
 *
 *  Naming conventions:
 *   • "sbconfig" → SBConfig cache
 *   • "sbjson"   → SBJson cache
 *   • "sbtype"   → SBType cache
 *   • "nbt"      → NBT cache (optional, for MC-related modules)
 *
 *  Notes:
 *   • Paths ("data/*.json") are relative; caller is responsible for ensuring
 *     directories exist.
 *   • AccessManager wiring is handled indirectly by BridgeCacheLogic once
 *     AccessManager is initialized.
 *   • Add future caches here following the same template.
 *
 *  Example:
 *   • Call once at engine startup:
 *
 *       CacheInitializer.initializeCaches();
 *
 * ============================================================
 */

package com.daddyzilla.sbengine.sbcore.bootstrap.Initializers;

import com.daddyzilla.sbengine.sbcore.bridgelayer.AccessManager;
import com.daddyzilla.sbengine.sbcore.bridgelayer.BridgeCacheLogic;

import com.daddyzilla.sbengine.sbcore.componentlayer.componentcache.componentcachedata.SBComponentCacheData;
import com.daddyzilla.sbengine.sbcore.componentlayer.componentcache.componentcachelogic.SBComponentCacheLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbconfiglogic.SBConfigLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonObjectLogic;

import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachedata.SBConfigCacheData;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachedata.SBJsonCacheData;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachedata.SBTypeCacheData;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachelogic.SBConfigCacheLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachelogic.SBJsonCacheLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachelogic.SBTypeCacheLogic;

import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachedata.NBTCacheData;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachelogic.NBTCacheLogic;

import java.io.File;
import java.lang.reflect.Constructor;
import java.nio.file.Path;

public final class CacheInitializer {

    private CacheInitializer() {}

    public static void initializeCaches() {
        ensureDataDir();

        AccessManager am = AccessManager.getInstance();

        // -------------------------
        // SBConfig cache (component wrapper + engine wiring)
        // -------------------------
        SBConfigCacheData configCacheData = new SBConfigCacheData();
        File configCacheFile = new File("data/sbconfig_cache.json");
        SBConfigCacheLogic configCacheLogic = new SBConfigCacheLogic(configCacheData, configCacheFile);

        SBComponentCacheData<SBConfigLogic> configComponentCacheData =
            new SBComponentCacheData<>(configCacheLogic);
        SBComponentCacheLogic<SBConfigLogic> configComponentCacheLogic =
            new SBComponentCacheLogic<>(configComponentCacheData);

        BridgeCacheLogic.register("sbconfig", configComponentCacheLogic);
        am.setConfigCache(configCacheLogic);
        am.registerCache("sbconfig", configCacheLogic);

        // -------------------------
        // SBJson cache (component wrapper + engine wiring)
        // -------------------------
        SBJsonCacheData jsonCacheData = new SBJsonCacheData();
        File jsonCacheFile = new File("data/sbjson_cache.json");
        SBJsonCacheLogic jsonCacheLogic = new SBJsonCacheLogic(jsonCacheData, jsonCacheFile);

        SBComponentCacheData<SBJsonObjectLogic> jsonComponentCacheData =
            new SBComponentCacheData<>(jsonCacheLogic);
        SBComponentCacheLogic<SBJsonObjectLogic> jsonComponentCacheLogic =
            new SBComponentCacheLogic<>(jsonComponentCacheData);

        BridgeCacheLogic.register("sbjson", jsonComponentCacheLogic);
        am.setJsonCache(jsonCacheLogic);
        am.registerCache("sbjson", jsonCacheLogic);

        // -------------------------
        // SBType cache (engine wiring ONLY — no component wrapper)
        // -------------------------
        SBTypeCacheData typeCacheData = new SBTypeCacheData();
        File typeCacheFile = new File("data/sbtype_cache.json");
        SBTypeCacheLogic typeCacheLogic = createTypeCacheLogic(typeCacheData, typeCacheFile);

        am.setTypeCache(typeCacheLogic);
        am.registerCache("sbtype", typeCacheLogic);

        // -------------------------
        // NBT cache (engine wiring ONLY — no component wrapper)
        // -------------------------
        NBTCacheData nbtCacheData = new NBTCacheData();
        File nbtCacheFile = new File("data/nbt_cache.json");
        NBTCacheLogic nbtCacheLogic = new NBTCacheLogic(nbtCacheData, nbtCacheFile);

        am.setNbtCache(nbtCacheLogic);
        am.registerCache("nbt", nbtCacheLogic);
    }

    private static void ensureDataDir() {
        File dir = new File("data");
        if (!dir.exists()) dir.mkdirs();
    }

    /**
     * Handle different constructor shapes for SBTypeCacheLogic across branches.
     */
    private static SBTypeCacheLogic createTypeCacheLogic(SBTypeCacheData data, File file) {
        try {
            Constructor<SBTypeCacheLogic> c1 =
                SBTypeCacheLogic.class.getConstructor(SBTypeCacheData.class, File.class);
            return c1.newInstance(data, file);
        } catch (NoSuchMethodException ignored) {
        } catch (Exception e) {
            throw new RuntimeException("SBTypeCacheLogic(SBTypeCacheData, File) failed", e);
        }

        try {
            Constructor<SBTypeCacheLogic> c2 =
                SBTypeCacheLogic.class.getConstructor(SBTypeCacheData.class, Path.class);
            return c2.newInstance(data, file.toPath());
        } catch (NoSuchMethodException ignored) {
        } catch (Exception e) {
            throw new RuntimeException("SBTypeCacheLogic(SBTypeCacheData, Path) failed", e);
        }

        try {
            Constructor<SBTypeCacheLogic> c3 =
                SBTypeCacheLogic.class.getConstructor(SBTypeCacheData.class, String.class);
            return c3.newInstance(data, file.getPath());
        } catch (NoSuchMethodException ignored) {
        } catch (Exception e) {
            throw new RuntimeException("SBTypeCacheLogic(SBTypeCacheData, String) failed", e);
        }

        try {
            Constructor<SBTypeCacheLogic> c4 =
                SBTypeCacheLogic.class.getConstructor(SBTypeCacheData.class);
            return c4.newInstance(data);
        } catch (NoSuchMethodException ignored) {
        } catch (Exception e) {
            throw new RuntimeException("SBTypeCacheLogic(SBTypeCacheData) failed", e);
        }

        throw new IllegalStateException("No supported SBTypeCacheLogic constructor found");
    }
}
