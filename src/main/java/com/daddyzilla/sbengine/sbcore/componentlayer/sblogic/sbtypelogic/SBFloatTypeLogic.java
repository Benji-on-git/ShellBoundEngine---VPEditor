/**
 * ===============================================================
 *  SBEngine - SBFloatTypeLogic
 * ===============================================================
 *  Layer: Component (Logic) — SBType
 *
 *  Purpose
 *  -------
 *  Provides logic for SBEngine's "float" type:
 *   • Handles serialization to/from streams
 *   • Parses from various Java inputs (String, Number, Float)
 *   • Converts to/from SBJson representations
 *   • Supports dynamic method resolution (SBMethodResolver)
 *
 *  Responsibilities
 *  ----------------
 *  • Define "float" as a registered SBType
 *  • Serialize/deserialize values via DataInputStream/DataOutputStream
 *  • Parse input objects safely into SBFloatTypeData
 *  • Bridge JSON <-> SBFloatTypeData
 *  • Expose methods dynamically for runtime resolution
 * ===============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbtypelogic;

import com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonPrimitiveData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbtypedata.SBFloatTypeData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonElementLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonPrimitiveLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.SBTypeInterface;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Map;
import java.util.Set;

/**
 * Logic for SBFloat, enabling serialization, parsing, JSON, and dynamic resolution.
 */
public class SBFloatTypeLogic implements SBTypeInterface<SBFloatTypeData>, SBMethodResolver {

    @Override
    public String getName() {
        return "float";
    }

    @Override
    public SBFloatTypeData read(DataInputStream in, Map<String, Object> args) throws IOException {
        return new SBFloatTypeData(in.readFloat());
    }

    @Override
    public void write(DataOutputStream out, SBFloatTypeData value, Map<String, Object> args) throws IOException {
        out.writeFloat(value.value);
    }

    @Override
    public SBFloatTypeData parse(Object input, Map<String, Object> args) {
        if (input instanceof Float f) return new SBFloatTypeData(f);
        if (input instanceof Number n) return new SBFloatTypeData(n.floatValue());
        if (input instanceof String s) return new SBFloatTypeData(Float.parseFloat(s));
        throw new IllegalArgumentException("Cannot parse into SBFloat: " + input);
    }

    @Override
    public Class<SBFloatTypeData> getTypeClass() {
        return SBFloatTypeData.class;
    }

    @Override
    public SBFloatTypeData fromJson(SBJsonElementLogic json) {
        if (json instanceof SBJsonPrimitiveLogic primitive) {
            return new SBFloatTypeData(Float.parseFloat(primitive.getAsString()));
        }
        throw new IllegalArgumentException("Invalid JSON element for SBFloat");
    }

    @Override
    public SBJsonElementLogic toJson(SBFloatTypeData value) {
        return new SBJsonPrimitiveLogic(new SBJsonPrimitiveData(Float.toString(value.value)));
    }

    // === SBMethodResolver ===

    @Override
    public Set<String> getAvailableMethods() {
        return Set.of("getName", "getTypeClass", "parse", "fromJson", "toJson", "toString");
    }

    @Override
    public Object invoke(String methodName, Map<String, Object> args) {
        return switch (methodName) {
            case "getName" -> getName();
            case "getTypeClass" -> getTypeClass();
            case "parse" -> parse(args.get("input"), args);
            case "fromJson" -> fromJson((SBJsonElementLogic) args.get("json"));
            case "toJson" -> toJson((SBFloatTypeData) args.get("value"));
            case "toString" -> {
                Object val = args.get("input");
                if (val instanceof SBFloatTypeData f) yield Float.toString(f.value);
                yield val != null ? val.toString() : "null";
            }
            default -> throw new IllegalArgumentException("Unknown method: " + methodName);
        };
    }
}
