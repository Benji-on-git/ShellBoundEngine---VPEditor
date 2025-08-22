/**
 * ===============================================================
 *  SBEngine - SBLongTypeLogic
 * ===============================================================
 *  Layer: Component (Logic) — SBType
 *
 *  Purpose
 *  -------
 *  Provides logic for SBEngine's "long" type:
 *   • Wraps a primitive long into SBLongTypeData
 *   • Supports serialization to/from binary streams
 *   • Parses from Java inputs (Long, Number, String)
 *   • Converts to/from SBJson representation
 *   • Exposes reflection-style runtime methods
 *
 *  Responsibilities
 *  ----------------
 *  • Define "long" as a registered SBType
 *  • Handle serialization/deserialization with DataInput/Output
 *  • Parse generic inputs into SBLongTypeData
 *  • Bridge JSON <-> SBLongTypeData
 *  • Provide dynamic runtime methods (isPositive, isNegative, abs, etc.)
 * ===============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbtypelogic;

import com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonPrimitiveData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbtypedata.SBLongTypeData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonElementLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonPrimitiveLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.SBTypeInterface;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Map;
import java.util.Set;

/**
 * Logic for SBLong, enabling serialization, parsing, JSON conversion, and dynamic method resolution.
 */
public class SBLongTypeLogic implements SBTypeInterface<SBLongTypeData>, SBMethodResolver {

    @Override
    public String getName() {
        return "long";
    }

    @Override
    public SBLongTypeData read(DataInputStream in, Map<String, Object> args) throws IOException {
        return new SBLongTypeData(in.readLong());
    }

    @Override
    public void write(DataOutputStream out, SBLongTypeData value, Map<String, Object> args) throws IOException {
        out.writeLong(value.value);
    }

    @Override
    public SBLongTypeData parse(Object input, Map<String, Object> args) {
        if (input instanceof Long l) return new SBLongTypeData(l);
        if (input instanceof Number n) return new SBLongTypeData(n.longValue());
        if (input instanceof String s) return new SBLongTypeData(Long.parseLong(s));
        throw new IllegalArgumentException("Cannot parse into SBLong: " + input);
    }

    @Override
    public Class<SBLongTypeData> getTypeClass() {
        return SBLongTypeData.class;
    }

    @Override
    public SBLongTypeData fromJson(SBJsonElementLogic json) {
        if (json instanceof SBJsonPrimitiveLogic primitive) {
            return new SBLongTypeData(Long.parseLong(primitive.getAsString()));
        }
        throw new IllegalArgumentException("Invalid JSON element for SBLong");
    }

    @Override
    public SBJsonElementLogic toJson(SBLongTypeData value) {
        return new SBJsonPrimitiveLogic(new SBJsonPrimitiveData(Long.toString(value.value)));
    }

    // === SBMethodResolver ===

    @Override
    public Set<String> getAvailableMethods() {
        return Set.of("getName", "getTypeClass", "parse", "fromJson", "toJson", "isPositive", "isNegative", "abs");
    }

    @Override
    public Object invoke(String methodName, Map<String, Object> args) {
        return switch (methodName) {
            case "getName" -> getName();
            case "getTypeClass" -> getTypeClass();
            case "parse" -> parse(args.get("input"), args);
            case "fromJson" -> fromJson((SBJsonElementLogic) args.get("json"));
            case "toJson" -> toJson((SBLongTypeData) args.get("value"));
            case "isPositive" -> {
                Object val = args.get("input");
                if (val instanceof SBLongTypeData sbLong) yield sbLong.value > 0;
                yield false;
            }
            case "isNegative" -> {
                Object val = args.get("input");
                if (val instanceof SBLongTypeData sbLong) yield sbLong.value < 0;
                yield false;
            }
            case "abs" -> {
                Object val = args.get("input");
                if (val instanceof SBLongTypeData sbLong) yield new SBLongTypeData(Math.abs(sbLong.value));
                yield new SBLongTypeData(0L);
            }
            default -> throw new IllegalArgumentException("Unknown method: " + methodName);
        };
    }
}
