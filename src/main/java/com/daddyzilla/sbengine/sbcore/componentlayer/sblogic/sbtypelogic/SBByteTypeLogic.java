/**
 * ===============================================================
 *  SBEngine - SBByteTypeLogic
 * ===============================================================
 *  Layer: Component (Logic) — SBType
 *
 *  Purpose
 *  -------
 *  Logic wrapper for single byte values providing:
 *   • Serialization/deserialization of byte data
 *   • Parsing from String, Number, or Byte inputs
 *   • JSON conversion to/from SBJsonPrimitiveLogic
 *   • Dynamic method resolution through SBMethodResolver
 *
 *  Responsibilities
 *  ----------------
 *  • Define "byte" as a registered SBType
 *  • Read/write bytes via DataInputStream/DataOutputStream
 *  • Parse values from native Byte, Number, or String inputs
 *  • Convert bytes to/from JSON primitives
 *  • Expose reflective/dynamic access via SBMethodResolver
 * ===============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbtypelogic;

import com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonPrimitiveData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbtypedata.SBByteTypeData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonElementLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonPrimitiveLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.SBTypeInterface;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Map;
import java.util.Set;

/**
 * Logic for SBByte, enabling serialization, parsing, and dynamic resolution.
 */
public class SBByteTypeLogic implements SBTypeInterface<SBByteTypeData>, SBMethodResolver {

    @Override
    public String getName() {
        return "byte";
    }

    @Override
    public SBByteTypeData read(DataInputStream in, Map<String, Object> args) throws IOException {
        return new SBByteTypeData(in.readByte());
    }

    @Override
    public void write(DataOutputStream out, SBByteTypeData value, Map<String, Object> args) throws IOException {
        out.writeByte(value.value);
    }

    @Override
    public SBByteTypeData parse(Object input, Map<String, Object> args) {
        if (input instanceof Byte b) return new SBByteTypeData(b);
        if (input instanceof Number n) return new SBByteTypeData(n.byteValue());
        if (input instanceof String s) return new SBByteTypeData(Byte.parseByte(s));
        throw new IllegalArgumentException("Cannot parse into SBByte: " + input);
    }

    @Override
    public Class<SBByteTypeData> getTypeClass() {
        return SBByteTypeData.class;
    }

    @Override
    public SBByteTypeData fromJson(SBJsonElementLogic json) {
        if (json instanceof SBJsonPrimitiveLogic primitive) {
            return new SBByteTypeData(Byte.parseByte(primitive.getAsString()));
        }
        throw new IllegalArgumentException("Invalid JSON element for SBByte");
    }

    @Override
    public SBJsonElementLogic toJson(SBByteTypeData value) {
        return new SBJsonPrimitiveLogic(new SBJsonPrimitiveData(Byte.toString(value.value)));
    }

    // === SBMethodResolver Implementation ===

    @Override
    public Set<String> getAvailableMethods() {
        return Set.of("getName", "getTypeClass", "parse", "fromJson", "toJson");
    }

    @Override
    public Object invoke(String methodName, Map<String, Object> args) {
        return switch (methodName) {
            case "getName" -> getName();
            case "getTypeClass" -> getTypeClass();
            case "parse" -> parse(args.get("value"), args);
            case "fromJson" -> fromJson((SBJsonElementLogic) args.get("json"));
            case "toJson" -> toJson((SBByteTypeData) args.get("value"));
            default -> throw new IllegalArgumentException("Unknown method: " + methodName);
        };
    }
}
