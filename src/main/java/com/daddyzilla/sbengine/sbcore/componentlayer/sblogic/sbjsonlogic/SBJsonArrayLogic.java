/**
 * ===============================================================
 *  SBEngine - SBJsonArrayLogic
 * ===============================================================
 *  Layer: Component (Logic) — SBJson
 *
 *  Purpose
 *  -------
 *  Provides logic wrapper around SBJsonArrayData.
 *  Supports iterable behavior, JSON serialization, and 
 *  dynamic method resolution for array operations.
 *
 *  Responsibilities
 *  ----------------
 *  • Wrap SBJsonArrayData and expose logic-based API
 *  • Add, get, clear, and check elements
 *  • Convert elements to SBJsonElementLogic or raw lists
 *  • Provide safe iteration over array elements
 *  • Serialize contents to JSON string
 *  • Expose dynamic method access via SBMethodResolver
 * ===============================================================
 */

 
package com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic;

import com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonArrayData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonElementData;

import java.util.*;

/**
 * Logic wrapper for SBJsonArrayData providing iterable behavior and JSON serialization.
 */
public class SBJsonArrayLogic extends SBJsonElementLogic
        implements Iterable<SBJsonElementLogic>, SBMethodResolver, SBJsonSerializableLogic {

    private final SBJsonArrayData data;

    // ✅ Added default constructor
    public SBJsonArrayLogic() {
        this.data = new SBJsonArrayData();
    }

    public SBJsonArrayLogic(SBJsonArrayData data) {
        this.data = data;
    }

    public void add(SBJsonElementLogic element) {
        data.add(element.getData());
    }

    public SBJsonElementLogic get(int index) {
        return SBJsonElementLogic.wrap(data.get(index));
    }

    public int size() {
        return data.size();
    }

    public void clear() {
        data.clear();
    }

    public boolean contains(SBJsonElementLogic element) {
        return data.contains(element.getData());
    }

    public List<SBJsonElementData> getElements() {
        return data.getElements();
    }

    public List<SBJsonElementLogic> toList() {
        List<SBJsonElementLogic> result = new ArrayList<>();
        for (SBJsonElementData elem : data.getElements()) {
            result.add(SBJsonElementLogic.wrap(elem));
        }
        return result;
    }

    @Override
    public Iterator<SBJsonElementLogic> iterator() {
        return new Iterator<>() {
            private final Iterator<SBJsonElementData> it = data.getElements().iterator();

            @Override
            public boolean hasNext() {
                return it.hasNext();
            }

            @Override
            public SBJsonElementLogic next() {
                return SBJsonElementLogic.wrap(it.next());
            }
        };
    }

    @Override
    public String toJsonString() {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        boolean first = true;
        for (SBJsonElementData element : data.getElements()) {
            if (!first) sb.append(",");
            SBJsonElementLogic logic = SBJsonElementLogic.wrap(element);
            if (logic instanceof SBJsonSerializableLogic serializable) {
                sb.append(serializable.toJsonString());
            } else {
                sb.append("null");
            }
            first = false;
        }
        sb.append("]");
        return sb.toString();
    }

    @Override
    public SBJsonElementData getData() {
        return data;
    }

    // === SBMethodResolver Implementation ===

    @Override
    public Set<String> getAvailableMethods() {
        return Set.of("size", "get", "clear", "toList", "toString");
    }

    @Override
    public Object invoke(String methodName, Map<String, Object> args) {
        return switch (methodName) {
            case "size" -> size();
            case "clear" -> {
                clear();
                yield null;
            }
            case "get" -> {
                Object indexObj = args.get("index");
                if (indexObj instanceof Number number) {
                    int index = number.intValue();
                    yield get(index);
                }
                throw new IllegalArgumentException("Missing or invalid 'index' argument for 'get'");
            }
            case "toList" -> toList();
            case "toString" -> toJsonString();
            default -> throw new IllegalArgumentException("Unknown method: " + methodName);
        };
    }
}
