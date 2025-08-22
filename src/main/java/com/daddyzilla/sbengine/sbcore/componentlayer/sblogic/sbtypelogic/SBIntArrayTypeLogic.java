/**
 * ===============================================================
 *  SBEngine - SBIntArrayTypeLogic
 * ===============================================================
 *  Layer: Component (Logic) — SBType
 *
 *  Purpose
 *  -------
 *  Provides logic for SBEngine's "int_array" type:
 *   • Supports fixed-length and dynamic-length int arrays
 *   • Handles serialization to/from streams
 *   • Parses arrays from raw Java input (int[], CSV String)
 *   • Converts to/from SBJson representation (compact CSV)
 *   • Exposes runtime methods via SBMethodResolver
 *
 *  Responsibilities
 *  ----------------
 *  • Define "int_array" as a registered SBType
 *  • Manage serialization/deserialization with DataInput/Output
 *  • Parse Java objects and Strings into SBIntArrayTypeData
 *  • Bridge JSON <-> SBIntArrayTypeData
 *  • Provide runtime reflection-style invocation (length, parse, etc.)
 * ===============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbtypelogic;

import com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonPrimitiveData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbtypedata.SBIntArrayTypeData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonElementLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonPrimitiveLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.SBTypeInterface;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;

/**
 * Logic for SBIntArray with optional dynamic length via args.
 */
public class SBIntArrayTypeLogic implements SBTypeInterface<SBIntArrayTypeData>, SBMethodResolver {

    @Override
    public String getName() {
        return "int_array";
    }

    @Override
    public SBIntArrayTypeData read(DataInputStream in, Map<String, Object> args) throws IOException {
        int length = (int) args.getOrDefault("length", in.readInt());
        int[] data = new int[length];
        for (int i = 0; i < length; i++) {
            data[i] = in.readInt();
        }
        return new SBIntArrayTypeData(data);
    }

    @Override
    public void write(DataOutputStream out, SBIntArrayTypeData value, Map<String, Object> args) throws IOException {
        out.writeInt(value.value.length);
        for (int v : value.value) {
            out.writeInt(v);
        }
    }

    @Override
    public SBIntArrayTypeData parse(Object input, Map<String, Object> args) {
        if (input instanceof int[] ints) return new SBIntArrayTypeData(ints);
        if (input instanceof String str) {
            String[] tokens = str.split(",");
            int[] parsed = Arrays.stream(tokens)
                    .map(String::trim)
                    .mapToInt(Integer::parseInt)
                    .toArray();
            return new SBIntArrayTypeData(parsed);
        }
        throw new IllegalArgumentException("Cannot parse into SBIntArray: " + input);
    }

    @Override
    public Class<SBIntArrayTypeData> getTypeClass() {
        return SBIntArrayTypeData.class;
    }

    @Override
    public SBIntArrayTypeData fromJson(SBJsonElementLogic json) {
        if (json instanceof SBJsonPrimitiveLogic primitive) {
            String str = primitive.getAsString();
            return parse(str, Map.of());
        }
        throw new IllegalArgumentException("Invalid JSON element for SBIntArray");
    }

    @Override
    public SBJsonElementLogic toJson(SBIntArrayTypeData value) {
        String csv = Arrays.toString(value.value).replaceAll("[\\[\\]\\s]", ""); // compact CSV
        return new SBJsonPrimitiveLogic(new SBJsonPrimitiveData(csv));
    }

    @Override
    public Set<String> getAvailableMethods() {
        return Set.of("getName", "getTypeClass", "parse", "fromJson", "toJson", "length");
    }

    @Override
    public Object invoke(String methodName, Map<String, Object> args) {
        return switch (methodName) {
            case "getName" -> getName();
            case "getTypeClass" -> getTypeClass();
            case "parse" -> parse(args.get("input"), args);
            case "fromJson" -> fromJson((SBJsonElementLogic) args.get("json"));
            case "toJson" -> toJson((SBIntArrayTypeData) args.get("value"));
            case "length" -> {
                Object val = args.get("input");
                if (val instanceof SBIntArrayTypeData array) yield array.value.length;
                yield 0;
            }
            default -> throw new IllegalArgumentException("Unknown method: " + methodName);
        };
    }
}
