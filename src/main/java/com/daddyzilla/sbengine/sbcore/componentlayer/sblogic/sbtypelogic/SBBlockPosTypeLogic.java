/**
 * ===============================================================
 *  SBEngine - SBBlockPosTypeLogic
 * ===============================================================
 *  Layer: Component (Logic) — SBType
 *
 *  Purpose
 *  -------
 *  Logic wrapper for SBBlockPosTypeData providing:
 *   • Serialization/deserialization to streams
 *   • Parsing from strings, arrays, and raw objects
 *   • JSON conversion to/from SBJsonElementLogic (object form)
 *   • Dynamic method resolution through SBMethodResolver
 *
 *  Responsibilities
 *  ----------------
 *  • Define "block_pos" as a registered SBType (x, y, z integers)
 *  • Read/write block position values via DataInputStream/DataOutputStream
 *  • Parse block position data from common input formats
 *  • Convert SBBlockPosTypeData to/from structured JSON objects
 *  • Expose reflective/dynamic access via SBMethodResolver
 * ===============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbtypelogic;

import com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbtypedata.SBBlockPosTypeData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonElementLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonObjectLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonPrimitiveLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.SBTypeInterface;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Map;
import java.util.Set;

public class SBBlockPosTypeLogic implements SBTypeInterface<SBBlockPosTypeData>, SBMethodResolver {

    @Override
    public String getName() {
        return "block_pos";
    }

    @Override
    public SBBlockPosTypeData read(DataInputStream in, Map<String, Object> args) throws IOException {
        int x = in.readInt();
        int y = in.readInt();
        int z = in.readInt();
        return new SBBlockPosTypeData(x, y, z);
    }

    @Override
    public void write(DataOutputStream out, SBBlockPosTypeData value, Map<String, Object> args) throws IOException {
        out.writeInt(value.getX());
        out.writeInt(value.getY());
        out.writeInt(value.getZ());
    }

    @Override
    public SBBlockPosTypeData parse(Object input, Map<String, Object> args) {
        if (input instanceof SBBlockPosTypeData pos) return pos;
        if (input instanceof int[] arr && arr.length == 3)
            return new SBBlockPosTypeData(arr[0], arr[1], arr[2]);
        if (input instanceof String str) {
            String[] split = str.split(",");
            if (split.length == 3) {
                try {
                    int x = Integer.parseInt(split[0].trim());
                    int y = Integer.parseInt(split[1].trim());
                    int z = Integer.parseInt(split[2].trim());
                    return new SBBlockPosTypeData(x, y, z);
                } catch (NumberFormatException ignored) {}
            }
        }
        throw new IllegalArgumentException("Cannot parse to SBBlockPos: " + input);
    }

    @Override
    public Class<SBBlockPosTypeData> getTypeClass() {
        return SBBlockPosTypeData.class;
    }

    // === Implement fromJson and toJson ===

    @Override
    public SBBlockPosTypeData fromJson(SBJsonElementLogic json) {
        if (!(json instanceof SBJsonObjectLogic obj)) {
            throw new IllegalArgumentException("Invalid JSON for SBBlockPos: Expected object, got " + json.getClass().getSimpleName());
        }

        // Safe extraction with default values in case keys are missing
        int x = 0, y = 0, z = 0;

        SBJsonElementLogic xElem = obj.get("x");
        SBJsonElementLogic yElem = obj.get("y");
        SBJsonElementLogic zElem = obj.get("z");

        if (xElem instanceof SBJsonPrimitiveLogic xp) {
            x = xp.getAsInt();
        }
        if (yElem instanceof SBJsonPrimitiveLogic yp) {
            y = yp.getAsInt();
        }
        if (zElem instanceof SBJsonPrimitiveLogic zp) {
            z = zp.getAsInt();
        }

        return new SBBlockPosTypeData(x, y, z);
    }

    @Override
    public SBJsonElementLogic toJson(SBBlockPosTypeData value) {
        SBJsonObjectLogic obj = new SBJsonObjectLogic();
        obj.addProperty("x", value.getX());
        obj.addProperty("y", value.getY());
        obj.addProperty("z", value.getZ());
        return obj;
    }

    // === SBMethodResolver implementation ===

    @Override
    public Set<String> getAvailableMethods() {
        return Set.of("getName", "getTypeClass", "parse", "fromJson", "toJson");
    }

    @Override
    public Object invoke(String methodName, Map<String, Object> args) {
        return switch (methodName) {
            case "getName" -> getName();
            case "getTypeClass" -> getTypeClass();
            case "parse" -> {
                Object input = args.get("value");
                yield parse(input, args);
            }
            case "fromJson" -> {
                SBJsonElementLogic json = (SBJsonElementLogic) args.get("json");
                yield fromJson(json);
            }
            case "toJson" -> {
                SBBlockPosTypeData value = (SBBlockPosTypeData) args.get("value");
                yield toJson(value);
            }
            default -> throw new IllegalArgumentException("Unknown method: " + methodName);
        };
    }
}
