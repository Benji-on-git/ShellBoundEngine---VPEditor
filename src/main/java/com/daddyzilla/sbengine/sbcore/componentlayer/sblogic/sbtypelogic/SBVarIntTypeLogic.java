/**
 * ===============================================================
 *  SBEngine - SBVarIntTypeLogic
 * ===============================================================
 *  Layer: Component (Logic) — SBType
 *
 *  Purpose
 *  -------
 *  Implements the "VarInt" type used for compact integer encoding:
 *   • Binary I/O using 7-bit continuation (LEB128-style) varint
 *   • Parsing from generic inputs (String/Number → Integer)
 *   • JSON bridge via SBJson* wrappers (string form)
 *   • Reflection-style invocation via SBMethodResolver
 *
 *  Responsibilities
 *  ----------------
 *  • Define type name: "VarInt"
 *  • Encode/decode integers using VarIntUtils (7 data bits per byte, MSB=continue)
 *  • Convert between Integer ↔ JSON/string ↔ binary
 *
 *  Binary Encoding (VarIntUtils)
 *  -----------------------------
 *  - Each byte carries 7 value bits; the high bit (0x80) indicates continuation.
 *  - Writes least-significant 7 bits first, then shifts, repeating while non-zero.
 *  - Read stops when a byte with MSB=0 is encountered.
 *  Limits: up to 5 bytes for 32-bit values; throws if more than 5 bytes are read.
 *
 *  JSON Form
 *  ---------
 *  Plain JSON string of the decimal integer, e.g. "12345" or "-7".
 *
 *  Parsing
 *  -------
 *  • Accepts Number or String (Integer.parseInt on toString()).
 *  • Throws IllegalArgumentException for invalid inputs.
 *
 *  Notes
 *  -----
 *  • Encoding matches common VarInt/LEB128 patterns (7-bit groups).
 *  • Negative values encode using two’s-complement representation.
 *  • Keep binary and JSON forms consistent across platforms.
 * ===============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbtypelogic;

import com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonPrimitiveData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonElementLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonPrimitiveLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.SBTypeInterface;
import com.daddyzilla.sbengine.sbcore.services.sbtools.sbutils.VarIntUtils;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Map;
import java.util.Set;

/**
 * Logic for VarInt serialization, JSON conversion, and dynamic method resolution.
 */
public class SBVarIntTypeLogic implements SBTypeInterface<Integer>, SBMethodResolver {

    @Override
    public String getName() {
        return "VarInt";
    }

    @Override
    public Integer read(DataInputStream in, Map<String, Object> args) throws IOException {
        return VarIntUtils.readVarInt(in);
    }

    @Override
    public void write(DataOutputStream out, Integer value, Map<String, Object> args) throws IOException {
        VarIntUtils.writeVarInt(out, value);
    }

    @Override
    public Integer parse(Object input, Map<String, Object> args) {
        return Integer.parseInt(input.toString());
    }

    @Override
    public Class<Integer> getTypeClass() {
        return Integer.class;
    }

    @Override
    public Integer fromJson(SBJsonElementLogic json) {
        if (json instanceof SBJsonPrimitiveLogic primitive) {
            return Integer.parseInt(primitive.getAsString());
        }
        throw new IllegalArgumentException("Invalid JSON element for VarInt");
    }

    @Override
    public SBJsonElementLogic toJson(Integer value) {
        return new SBJsonPrimitiveLogic(new SBJsonPrimitiveData(value.toString()));
    }

    // === SBMethodResolver Support ===

    @Override
    public Set<String> getAvailableMethods() {
        return Set.of("getName", "getTypeClass", "parse", "fromJson", "toJson");
    }

    @Override
    public Object invoke(String method, Map<String, Object> args) {
        return switch (method) {
            case "getName" -> getName();
            case "getTypeClass" -> getTypeClass();
            case "parse" -> parse(args.get("input"), args);
            case "fromJson" -> fromJson((SBJsonElementLogic) args.get("json"));
            case "toJson" -> toJson((Integer) args.get("value"));
            default -> throw new IllegalArgumentException("Unknown method: " + method);
        };
    }
}
