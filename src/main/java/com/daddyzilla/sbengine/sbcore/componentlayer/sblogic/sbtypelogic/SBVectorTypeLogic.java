/**
 * ===============================================================
 *  SBEngine - SBVectorTypeLogic
 * ===============================================================
 *  Layer: Component (Logic) — SBType
 *
 *  Purpose
 *  -------
 *  Defines the "vector" type (double x,y,z) and provides:
 *   • Binary I/O (read/write three doubles)
 *   • Parsing from String "x,y,z" or double[3]
 *   • JSON bridge via SBJson* wrappers (comma-separated string)
 *   • Reflection-style dispatch via SBMethodResolver
 *
 *  Responsibilities
 *  ----------------
 *  • Name: "vector"
 *  • read(...)  -> SBVectorTypeData from DataInputStream (x,y,z as doubles)
 *  • write(...) -> three doubles to DataOutputStream
 *  • parse(...) -> accept SBVectorTypeData | double[3] | "x,y,z"
 *  • fromJson(...) / toJson(...) as primitive JSON string "x,y,z"
 *  • Extra method "magnitude" (Euclidean length) via resolver
 *
 *  JSON Form
 *  ---------
 *  Primitive string: "<x>,<y>,<z>" (e.g., "1.0,0.5,-2.25")
 *
 *  Notes
 *  -----
 *  • Throws IllegalArgumentException on malformed inputs.
 *  • Keep binary and JSON conventions consistent across modules.
 * ===============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbtypelogic;

import com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonPrimitiveData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbtypedata.SBVectorTypeData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonElementLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonPrimitiveLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.SBTypeInterface;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Map;
import java.util.Set;

public class SBVectorTypeLogic implements SBTypeInterface<SBVectorTypeData>, SBMethodResolver {

    @Override
    public String getName() {
        return "vector";
    }

    @Override
    public SBVectorTypeData read(DataInputStream in, Map<String, Object> args) throws IOException {
        double x = in.readDouble();
        double y = in.readDouble();
        double z = in.readDouble();
        return new SBVectorTypeData(x, y, z);
    }

    @Override
    public void write(DataOutputStream out, SBVectorTypeData value, Map<String, Object> args) throws IOException {
        out.writeDouble(value.getX());
        out.writeDouble(value.getY());
        out.writeDouble(value.getZ());
    }

    @Override
    public SBVectorTypeData parse(Object input, Map<String, Object> args) {
        if (input instanceof SBVectorTypeData vector) return vector;
        if (input instanceof double[] arr && arr.length == 3)
            return new SBVectorTypeData(arr[0], arr[1], arr[2]);
        if (input instanceof String str) {
            String[] split = str.split(",");
            if (split.length == 3) {
                try {
                    double x = Double.parseDouble(split[0].trim());
                    double y = Double.parseDouble(split[1].trim());
                    double z = Double.parseDouble(split[2].trim());
                    return new SBVectorTypeData(x, y, z);
                } catch (NumberFormatException ignored) {}
            }
        }
        throw new IllegalArgumentException("Cannot parse to SBVector: " + input);
    }

    @Override
    public Class<SBVectorTypeData> getTypeClass() {
        return SBVectorTypeData.class;
    }

    @Override
    public SBVectorTypeData fromJson(SBJsonElementLogic json) {
        if (json instanceof SBJsonPrimitiveLogic primitive) {
            return parse(primitive.getAsString(), Map.of());
        }
        throw new IllegalArgumentException("Invalid JSON element for SBVector");
    }

    @Override
    public SBJsonElementLogic toJson(SBVectorTypeData value) {
        String str = value.getX() + "," + value.getY() + "," + value.getZ();
        return new SBJsonPrimitiveLogic(new SBJsonPrimitiveData(str));
    }

    // === SBMethodResolver ===

    @Override
    public Set<String> getAvailableMethods() {
        return Set.of("getName", "getTypeClass", "parse", "fromJson", "toJson", "magnitude");
    }

    @Override
    public Object invoke(String method, Map<String, Object> args) {
        return switch (method) {
            case "getName" -> getName();
            case "getTypeClass" -> getTypeClass();
            case "parse" -> parse(args.get("input"), args);
            case "fromJson" -> fromJson((SBJsonElementLogic) args.get("json"));
            case "toJson" -> toJson((SBVectorTypeData) args.get("value"));
            case "magnitude" -> {
                Object val = args.get("input");
                if (val instanceof SBVectorTypeData vec)
                    yield Math.sqrt(vec.getX() * vec.getX() + vec.getY() * vec.getY() + vec.getZ() * vec.getZ());
                yield 0.0;
            }
            default -> throw new IllegalArgumentException("Unknown method: " + method);
        };
    }
}
