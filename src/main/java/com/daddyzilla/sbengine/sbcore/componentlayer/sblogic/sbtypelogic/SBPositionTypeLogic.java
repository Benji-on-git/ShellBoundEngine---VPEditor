/**
 * ===============================================================
 *  SBEngine - SBPositionTypeLogic
 * ===============================================================
 *  Layer: Component (Logic) — SBType
 *
 *  Purpose
 *  -------
 *  Provides logic for SBEngine's "Position" type:
 *   • Wraps 3D coordinates into SBPositionTypeData
 *   • Supports optional compact encoding into a single long
 *   • Handles serialization to/from binary streams
 *   • Parses from Maps and comma-separated strings
 *   • Converts to/from SBJson representation
 *   • Exposes reflection-style runtime methods
 *
 *  Responsibilities
 *  ----------------
 *  • Define "Position" as a registered SBType
 *  • Support encoded (long) and raw (x,y,z) formats
 *  • Bridge JSON <-> SBPositionTypeData
 *  • Provide dynamic runtime methods:
 *       - encode() → long
 *       - distanceTo() → double
 * ===============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbtypelogic;

import com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonPrimitiveData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbtypedata.SBPositionTypeData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonElementLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonPrimitiveLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.SBTypeInterface;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Map;
import java.util.Set;

/**
 * Logic for SBPosition with serialization, parsing, JSON, and dynamic method invocation.
 */
public class SBPositionTypeLogic implements SBTypeInterface<SBPositionTypeData>, SBMethodResolver {

    @Override
    public String getName() {
        return "Position";
    }

    @Override
    public SBPositionTypeData read(DataInputStream in, Map<String, Object> args) throws IOException {
        boolean encoded = args.getOrDefault("encoded", false) instanceof Boolean b && b;
        if (encoded) {
            long val = in.readLong();
            return SBPositionTypeData.decodeFromLong(val);
        } else {
            double x = in.readDouble();
            double y = in.readDouble();
            double z = in.readDouble();
            return new SBPositionTypeData(x, y, z);
        }
    }

    @Override
    public void write(DataOutputStream out, SBPositionTypeData value, Map<String, Object> args) throws IOException {
        boolean encoded = args.getOrDefault("encoded", false) instanceof Boolean b && b;
        if (encoded) {
            out.writeLong(value.encodeToLong());
        } else {
            out.writeDouble(value.getX());
            out.writeDouble(value.getY());
            out.writeDouble(value.getZ());
        }
    }

    @Override
    public SBPositionTypeData parse(Object input, Map<String, Object> args) {
        if (input instanceof Map<?, ?> map) {
            double x = ((Number) map.get("x")).doubleValue();
            double y = ((Number) map.get("y")).doubleValue();
            double z = ((Number) map.get("z")).doubleValue();
            return new SBPositionTypeData(x, y, z);
        }
        if (input instanceof String s) {
            String[] parts = s.split(",");
            if (parts.length == 3) {
                double x = Double.parseDouble(parts[0].trim());
                double y = Double.parseDouble(parts[1].trim());
                double z = Double.parseDouble(parts[2].trim());
                return new SBPositionTypeData(x, y, z);
            }
        }
        throw new IllegalArgumentException("Cannot parse SBPosition from input: " + input);
    }

    @Override
    public Class<SBPositionTypeData> getTypeClass() {
        return SBPositionTypeData.class;
    }

    @Override
    public SBPositionTypeData fromJson(SBJsonElementLogic json) {
        if (json instanceof SBJsonPrimitiveLogic primitive) {
            return parse(primitive.getAsString(), Map.of());
        }
        throw new IllegalArgumentException("Invalid JSON element for SBPosition");
    }

    @Override
    public SBJsonElementLogic toJson(SBPositionTypeData value) {
        String serialized = value.getX() + "," + value.getY() + "," + value.getZ();
        return new SBJsonPrimitiveLogic(new SBJsonPrimitiveData(serialized));
    }

    // === SBMethodResolver Implementation ===

    @Override
    public Set<String> getAvailableMethods() {
        return Set.of("getName", "getTypeClass", "parse", "fromJson", "toJson", "encode", "distanceTo");
    }

    @Override
    public Object invoke(String method, Map<String, Object> args) {
        return switch (method) {
            case "getName" -> getName();
            case "getTypeClass" -> getTypeClass();
            case "parse" -> parse(args.get("input"), args);
            case "fromJson" -> fromJson((SBJsonElementLogic) args.get("json"));
            case "toJson" -> toJson((SBPositionTypeData) args.get("value"));
            case "encode" -> {
                Object val = args.get("input");
                if (val instanceof SBPositionTypeData pos) yield pos.encodeToLong();
                yield 0L;
            }
            case "distanceTo" -> {
                Object a = args.get("a");
                Object b = args.get("b");
                if (a instanceof SBPositionTypeData posA && b instanceof SBPositionTypeData posB)
                    yield posA.distanceTo(posB);
                yield -1.0;
            }
            default -> throw new IllegalArgumentException("Unknown method: " + method);
        };
    }
}
