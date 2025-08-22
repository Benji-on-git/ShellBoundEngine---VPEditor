/**
 * ===============================================================
 *  SBEngine - SBStringTypeLogic
 * ===============================================================
 *  Layer: Component (Logic) — SBType
 *
 *  Purpose
 *  -------
 *  Implements the SBEngine "string" type:
 *   • Binary I/O (read/write) with UTF-8 encoding
 *   • Parsing from arbitrary Object (via String.valueOf)
 *   • JSON bridge using SBJson* wrappers
 *   • Reflection-style method dispatch via SBMethodResolver
 *
 *  Responsibilities
 *  ----------------
 *  • Define type name: "string"
 *  • Ensure consistent UTF-8 encoding/decoding
 *  • Support parsing from objects, JSON, and binary streams
 *  • Expose runtime utility methods (e.g., length)
 *
 *  Notes
 *  -----
 *  • Binary length prefix uses unsigned short (max 65535 chars)
 *  • Could be upgraded to VarInt encoding for MC-like protocols
 *  • JSON form is a plain string primitive
 * ===============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbtypelogic;

import com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonPrimitiveData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbtypedata.SBStringTypeData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonElementLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonPrimitiveLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.SBTypeInterface;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Set;

/**
 * Logic for SBString, handling read/write/parse/JSON and dynamic method resolution.
 */
public class SBStringTypeLogic implements SBTypeInterface<SBStringTypeData>, SBMethodResolver {

    @Override
    public String getName() {
        return "string";
    }

    @Override
    public SBStringTypeData read(DataInputStream in, Map<String, Object> args) throws IOException {
        int length = in.readUnsignedShort(); // Optional: replace with VarInt
        byte[] bytes = new byte[length];
        in.readFully(bytes);
        return new SBStringTypeData(new String(bytes, StandardCharsets.UTF_8));
    }

    @Override
    public void write(DataOutputStream out, SBStringTypeData value, Map<String, Object> args) throws IOException {
        byte[] bytes = value.value.getBytes(StandardCharsets.UTF_8);
        out.writeShort(bytes.length); // Optional: replace with VarInt
        out.write(bytes);
    }

    @Override
    public SBStringTypeData parse(Object input, Map<String, Object> args) {
        return new SBStringTypeData(String.valueOf(input));
    }

    @Override
    public Class<SBStringTypeData> getTypeClass() {
        return SBStringTypeData.class;
    }

    @Override
    public SBStringTypeData fromJson(SBJsonElementLogic json) {
        if (json instanceof SBJsonPrimitiveLogic primitive) {
            return new SBStringTypeData(primitive.getAsString());
        }
        throw new IllegalArgumentException("Invalid JSON element for SBString");
    }

    @Override
    public SBJsonElementLogic toJson(SBStringTypeData value) {
        return new SBJsonPrimitiveLogic(new SBJsonPrimitiveData(value.value));
    }

    // === SBMethodResolver Implementation ===

    @Override
    public Set<String> getAvailableMethods() {
        return Set.of("getName", "getTypeClass", "parse", "fromJson", "toJson", "length");
    }

    @Override
    public Object invoke(String method, Map<String, Object> args) {
        return switch (method) {
            case "getName" -> getName();
            case "getTypeClass" -> getTypeClass();
            case "parse" -> parse(args.get("input"), args);
            case "fromJson" -> fromJson((SBJsonElementLogic) args.get("json"));
            case "toJson" -> toJson((SBStringTypeData) args.get("value"));
            case "length" -> {
                Object val = args.get("input");
                if (val instanceof SBStringTypeData s) yield s.value.length();
                yield val != null ? val.toString().length() : 0;
            }
            default -> throw new IllegalArgumentException("Unknown method: " + method);
        };
    }
}
