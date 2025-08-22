/**
 * ===============================================================
 *  SBEngine - SBConfigSectionLogic
 * ===============================================================
 *  Layer: Component (Logic) — SBConfig
 *
 *  Purpose
 *  -------
 *  Provides a logic wrapper around SBConfigSectionData via 
 *  SBJsonObjectLogic. Enables structured navigation of 
 *  configuration subsections and safe retrieval of typed values.
 *
 *  Responsibilities
 *  ----------------
 *  • Wrap SBJsonObjectLogic for section-level operations
 *  • Check presence of keys and enumerate keys
 *  • Retrieve typed values (string, int, long, double, boolean)
 *  • Retrieve lists of strings
 *  • Traverse nested config sections
 *  • Set/update keys with primitive values or nested sections
 *  • Provide raw SBJsonObjectLogic access when needed
 * ===============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbconfiglogic;

import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbconfigdata.SBConfigSectionData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonObjectData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Logic wrapper around a config section using SBJsonObjectLogic.
 * Allows type-safe access, fallback defaults, and structured config section traversal.
 */
public class SBConfigSectionLogic {

    private final SBJsonObjectLogic sectionLogic;

    public SBConfigSectionLogic(SBConfigSectionData data) {
        this.sectionLogic = new SBJsonObjectLogic(data.getData());
    }

    public SBConfigSectionLogic(SBJsonObjectLogic logic) {
        this.sectionLogic = logic != null ? logic : new SBJsonObjectLogic(new SBJsonObjectData());
    }

    public boolean contains(String key) {
        return sectionLogic.has(key);
    }

    public Set<String> getKeys() {
        return sectionLogic.keySet();
    }

    public SBConfigSectionLogic getSection(String key) {
        SBJsonElementLogic val = sectionLogic.get(key);
        if (val instanceof SBJsonObjectLogic obj) {
            return new SBConfigSectionLogic(obj);
        }
        return new SBConfigSectionLogic(new SBJsonObjectLogic(new SBJsonObjectData()));
    }

    public String getString(String key, String def) {
        SBJsonElementLogic val = sectionLogic.get(key);
        if (val instanceof SBJsonPrimitiveLogic primitive) {
            return primitive.getAsString();
        }
        return def;
    }

    public int getInt(String key, int def) {
        SBJsonElementLogic val = sectionLogic.get(key);
        if (val instanceof SBJsonPrimitiveLogic primitive) {
            try {
                return primitive.getAsInt();
            } catch (Exception ignored) {}
        }
        return def;
    }

    public long getLong(String key, long def) {
        SBJsonElementLogic val = sectionLogic.get(key);
        if (val instanceof SBJsonPrimitiveLogic primitive) {
            try {
                return primitive.getAsLong();
            } catch (Exception ignored) {}
        }
        return def;
    }

    public double getDouble(String key, double def) {
        SBJsonElementLogic val = sectionLogic.get(key);
        if (val instanceof SBJsonPrimitiveLogic primitive) {
            try {
                return primitive.getAsDouble();
            } catch (Exception ignored) {}
        }
        return def;
    }

    public boolean getBoolean(String key, boolean def) {
        SBJsonElementLogic val = sectionLogic.get(key);
        if (val instanceof SBJsonPrimitiveLogic primitive) {
            try {
                return primitive.getAsBoolean();
            } catch (Exception ignored) {}
        }
        return def;
    }

    public List<String> getStringList(String key) {
        List<String> result = new ArrayList<>();
        SBJsonElementLogic val = sectionLogic.get(key);
        if (val instanceof SBJsonArrayLogic array) {
            for (SBJsonElementLogic element : array) {
                if (element instanceof SBJsonPrimitiveLogic primitive) {
                    result.add(primitive.getAsString());
                }
            }
        }
        return result;
    }

    public void set(String key, Object value) {
        if (value == null) {
            sectionLogic.addProperty(key, "null");
        } else if (value instanceof String str) {
            sectionLogic.addProperty(key, str);
        } else if (value instanceof Number num) {
            sectionLogic.addProperty(key, num);
        } else if (value instanceof Boolean bool) {
            sectionLogic.addProperty(key, bool);
        } else if (value instanceof Character ch) {
            sectionLogic.addProperty(key, ch);
        } else if (value instanceof SBJsonElementLogic element) {
            sectionLogic.add(key, element);
        } else if (value instanceof SBConfigSectionLogic section) {
            sectionLogic.add(key, section.getRaw());
        } else {
            sectionLogic.addProperty(key, String.valueOf(value));
        }
    }

    public SBJsonObjectLogic getRaw() {
        return sectionLogic;
    }
}
