/**
 * ===============================================================
 *  SBEngine - UniversalRegistryData<T>
 * ===============================================================
 *  Layer: Component (Data) — Universal Registry
 *
 *  Purpose
 *  -------
 *  Raw data container for universal registries.  
 *  Stores bidirectional mappings between:
 *    • String type name → byte id  
 *    • byte id → factory instance (SBUniversalInterface<T>)
 *
 *  Responsibilities
 *  ----------------
 *  • Provides fast lookup of factories by name or ID  
 *  • Keeps registry state separate from logic layer  
 *  • Serves as the backing store for UniversalRegistryLogic
 *
 *  Notes
 *  -----
 *  • This class contains *only* maps (no logic).  
 *  • Logic such as registration and retrieval is handled in
 *    UniversalRegistryLogic.  
 *  • Thread-safety: currently uses HashMap — wrap/replace if
 *    concurrent access is required.
 * ===============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.universal.data;

import java.util.HashMap;
import java.util.Map;

import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.SBUniversalInterface;

public class UniversalRegistryData<T> {
    public final Map<String, Byte> nameToId = new HashMap<>();
    public final Map<Byte, SBUniversalInterface<T>> idToFactory = new HashMap<>();
}
