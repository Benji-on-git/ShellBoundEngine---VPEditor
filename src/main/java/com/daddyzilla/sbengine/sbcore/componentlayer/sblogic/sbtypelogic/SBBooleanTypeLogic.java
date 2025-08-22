/**
 * ===============================================================
 *  SBEngine - SBBooleanTypeLogic
 * ===============================================================
 *  Layer: Component (Logic) — SBType
 *
 *  Purpose
 *  -------
 *  Logic wrapper for Boolean values providing:
 *   • Serialization/deserialization to binary streams
 *   • Parsing from strings, numbers, and raw objects
 *   • JSON conversion to/from SBJsonElementLogic (primitive form)
 *   • Dynamic method resolution through SBMethodResolver
 *
 *  Responsibilities
 *  ----------------
 *  • Define "boolean" as a registered SBType
 *  • Read/write boolean values via DataInputStream/DataOutputStream
 *  • Parse boolean data from Boolean, String, or numeric inputs
 *  • Convert boolean values to/from SBJsonPrimitiveLogic
 *  • Expose reflective/dynamic access via SBMethodResolver
 * ===============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbtypelogic;

import com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonPrimitiveData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonElementLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonPrimitiveLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.SBTypeInterface;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Map;
import java.util.Set;

public class SBBooleanTypeLogic implements SBTypeInterface<Boolean>, SBMethodResolver {

    @Override
    public String getName() {
        return "boolean";
    }

    @Override
    public Boolean read(DataInputStream in, Map<String, Object> args) throws IOException {
        return in.readBoolean();
    }

    @Override
    public void write(DataOutputStream out, Boolean value, Map<String, Object> args) throws IOException {
        out.writeBoolean(value);
    }

    @Override
    public Boolean parse(Object input, Map<String, Object> args) {
        if (input instanceof Boolean) return (Boolean) input;
        if (input instanceof String) return Boolean.parseBoolean((String) input);
        if (input instanceof Number) return ((Number) input).intValue() != 0;
        throw new IllegalArgumentException("Cannot parse to boolean: " + input);
    }

    @Override
    public Class<Boolean> getTypeClass() {
        return Boolean.class;
    }

    // === Implement fromJson and toJson ===

    @Override
    public Boolean fromJson(SBJsonElementLogic json) {
        if (json instanceof SBJsonPrimitiveLogic prim) {
            return prim.getAsBoolean();
        }
        throw new IllegalArgumentException("Invalid JSON for Boolean: " + json);
    }

@Override
public SBJsonElementLogic toJson(Boolean value) {
    return new SBJsonPrimitiveLogic(new SBJsonPrimitiveData(value.toString()));
}
    // === SBMethodResolver implementation ===

    @Override
    public Set<String> getAvailableMethods() {
        return Set.of("getName", "getTypeClass", "parse", "fromJson", "toJson");
    }

    @Override
    public Object invoke(String methodName, Map<String, Object> args) {
        return switch (methodName) {
            case "getName" -> getName();
            case "getTypeClass" -> getTypeClass();
            case "parse" -> {
                Object input = args.get("value");
                yield parse(input, args);
            }
            case "fromJson" -> {
                SBJsonElementLogic json = (SBJsonElementLogic) args.get("json");
                yield fromJson(json);
            }
            case "toJson" -> {
                Boolean value = (Boolean) args.get("value");
                yield toJson(value);
            }
            default -> throw new IllegalArgumentException("Unknown method: " + methodName);
        };
    }
}
