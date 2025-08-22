/**
 * ===============================================================
 *  SBEngine - SBUUIDTypeLogic
 * ===============================================================
 *  Layer: Component (Logic) — SBType
 *
 *  Purpose
 *  -------
 *  Implements the SBEngine "uuid" type:
 *   • Binary I/O as two 64-bit longs (MSB, LSB)
 *   • Parsing from String / java.util.UUID
 *   • JSON bridge using SBJson* wrappers (string form)
 *   • Reflection-style invocation via SBMethodResolver
 *
 *  Responsibilities
 *  ----------------
 *  • Define type name: "uuid"
 *  • Ensure stable serialization/deserialization order (MSB, LSB)
 *  • Convert between UUID <-> JSON/string <-> binary
 *
 *  Binary Layout
 *  -------------
 *  write():  out.writeLong(uuid.getMostSignificantBits());
 *            out.writeLong(uuid.getLeastSignificantBits());
 *  read():   MSB = in.readLong(); LSB = in.readLong();
 *
 *  JSON Form
 *  ---------
 *  Plain JSON string: "123e4567-e89b-12d3-a456-426614174000"
 *
 *  Parsing
 *  -------
 *  • From UUID instance: pass-through
 *  • From String: UUID.fromString(s) (throws if invalid)
 *
 *  Notes
 *  -----
 *  • String JSON form is lowercase/standard UUID format
 *  • Keep MSB/LSB order consistent across platforms
 * ===============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbtypelogic;

import com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonPrimitiveData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbtypedata.SBUUIDTypeData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonElementLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonPrimitiveLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.SBTypeInterface;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Logic for SBUUID, enabling read/write/parse/JSON and dynamic method resolution.
 */
public class SBUUIDTypeLogic implements SBTypeInterface<SBUUIDTypeData>, SBMethodResolver {

    @Override
    public String getName() {
        return "uuid";
    }

    @Override
    public SBUUIDTypeData read(DataInputStream in, Map<String, Object> args) throws IOException {
        long most = in.readLong();
        long least = in.readLong();
        return new SBUUIDTypeData(new UUID(most, least));
    }

    @Override
    public void write(DataOutputStream out, SBUUIDTypeData value, Map<String, Object> args) throws IOException {
        out.writeLong(value.value.getMostSignificantBits());
        out.writeLong(value.value.getLeastSignificantBits());
    }

    @Override
    public SBUUIDTypeData parse(Object input, Map<String, Object> args) {
        if (input instanceof UUID u) return new SBUUIDTypeData(u);
        if (input instanceof String s) return new SBUUIDTypeData(UUID.fromString(s));
        throw new IllegalArgumentException("Cannot parse into SBUUID: " + input);
    }

    @Override
    public Class<SBUUIDTypeData> getTypeClass() {
        return SBUUIDTypeData.class;
    }

    @Override
    public SBUUIDTypeData fromJson(SBJsonElementLogic json) {
        if (json instanceof SBJsonPrimitiveLogic primitive) {
            return new SBUUIDTypeData(UUID.fromString(primitive.getAsString()));
        }
        throw new IllegalArgumentException("Invalid JSON element for SBUUID");
    }

    @Override
    public SBJsonElementLogic toJson(SBUUIDTypeData value) {
        return new SBJsonPrimitiveLogic(new SBJsonPrimitiveData(value.value.toString()));
    }

    // === SBMethodResolver Integration ===

    @Override
    public Set<String> getAvailableMethods() {
        return Set.of("getName", "getTypeClass", "parse", "fromJson", "toJson", "toString");
    }

    @Override
    public Object invoke(String method, Map<String, Object> args) {
        return switch (method) {
            case "getName" -> getName();
            case "getTypeClass" -> getTypeClass();
            case "parse" -> parse(args.get("input"), args);
            case "fromJson" -> fromJson((SBJsonElementLogic) args.get("json"));
            case "toJson" -> toJson((SBUUIDTypeData) args.get("value"));
            case "toString" -> {
                Object val = args.get("input");
                if (val instanceof SBUUIDTypeData uuid) yield uuid.value.toString();
                yield val != null ? val.toString() : "null";
            }
            default -> throw new IllegalArgumentException("Unknown method: " + method);
        };
    }
}
