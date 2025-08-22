/**
 * ===============================================================
 *  SBEngine - SBDoubleTypeLogic
 * ===============================================================
 *  Layer: Component (Logic) — SBType
 *
 *  Purpose
 *  -------
 *  Provides logic for SBEngine's "double" type:
 *   • Handles serialization to/from streams
 *   • Parses from various Java inputs (String, Number, Double)
 *   • Converts to/from SBJson representations
 *   • Supports dynamic method resolution (SBMethodResolver)
 *
 *  Responsibilities
 *  ----------------
 *  • Define "double" as a registered SBType
 *  • Serialize/deserialize values via DataInputStream/DataOutputStream
 *  • Parse input objects safely into SBDoubleTypeData
 *  • Bridge JSON <-> SBDoubleTypeData
 *  • Expose methods dynamically for runtime resolution
 * ===============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbtypelogic;

import com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonPrimitiveData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbtypedata.SBDoubleTypeData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonElementLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonPrimitiveLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.SBTypeInterface;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Map;
import java.util.Set;

/**
 * Logic for SBDouble, enabling serialization, parsing, and dynamic invocation.
 */
public class SBDoubleTypeLogic implements SBTypeInterface<SBDoubleTypeData>, SBMethodResolver {

    @Override
    public String getName() {
        return "double";
    }

    @Override
    public SBDoubleTypeData read(DataInputStream in, Map<String, Object> args) throws IOException {
        return new SBDoubleTypeData(in.readDouble());
    }

    @Override
    public void write(DataOutputStream out, SBDoubleTypeData value, Map<String, Object> args) throws IOException {
        out.writeDouble(value.value);
    }

    @Override
    public SBDoubleTypeData parse(Object input, Map<String, Object> args) {
        if (input instanceof Double d) return new SBDoubleTypeData(d);
        if (input instanceof Number n) return new SBDoubleTypeData(n.doubleValue());
        if (input instanceof String s) return new SBDoubleTypeData(Double.parseDouble(s));
        throw new IllegalArgumentException("Cannot parse into SBDouble: " + input);
    }

    @Override
    public Class<SBDoubleTypeData> getTypeClass() {
        return SBDoubleTypeData.class;
    }

    @Override
    public SBDoubleTypeData fromJson(SBJsonElementLogic json) {
        if (json instanceof SBJsonPrimitiveLogic primitive) {
            return new SBDoubleTypeData(Double.parseDouble(primitive.getAsString()));
        }
        throw new IllegalArgumentException("Invalid JSON element for SBDouble");
    }

    @Override
    public SBJsonElementLogic toJson(SBDoubleTypeData value) {
        return new SBJsonPrimitiveLogic(new SBJsonPrimitiveData(Double.toString(value.value)));
    }

    // === SBMethodResolver Implementation ===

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
            case "toJson" -> toJson((SBDoubleTypeData) args.get("value"));
            case "toString" -> {
                Object val = args.get("input");
                if (val instanceof SBDoubleTypeData d) yield Double.toString(d.value);
                yield val != null ? val.toString() : "null";
            }
            default -> throw new IllegalArgumentException("Unknown method: " + methodName);
        };
    }
}
