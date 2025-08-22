/**
 * ===============================================================
 *  SBEngine - SBAngleTypeLogic
 * ===============================================================
 *  Layer: Component (Logic) — SBType
 *
 *  Purpose
 *  -------
 *  Logic wrapper for SBAngleTypeData providing:
 *   • Serialization/deserialization to streams
 *   • Parsing from strings, arrays, and raw objects
 *   • JSON conversion to/from SBJsonElementLogic
 *   • Dynamic method resolution through SBMethodResolver
 *
 *  Responsibilities
 *  ----------------
 *  • Define "angle" as a registered SBType (yaw, pitch floats)
 *  • Read/write angle values via DataInputStream/DataOutputStream
 *  • Parse angle data from various input formats
 *  • Convert SBAngleTypeData to/from JSON arrays
 *  • Expose reflective/dynamic access via SBMethodResolver
 * ===============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbtypelogic;

import com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.*;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbtypedata.SBAngleTypeData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.*;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.SBTypeInterface;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Map;
import java.util.Set;

public class SBAngleTypeLogic implements SBTypeInterface<SBAngleTypeData>, SBMethodResolver {

    @Override
    public String getName() {
        return "angle";
    }

    @Override
    public SBAngleTypeData read(DataInputStream in, Map<String, Object> args) throws IOException {
        float yaw = in.readFloat();
        float pitch = in.readFloat();
        return new SBAngleTypeData(yaw, pitch);
    }

    @Override
    public void write(DataOutputStream out, SBAngleTypeData value, Map<String, Object> args) throws IOException {
        out.writeFloat(value.getYaw());
        out.writeFloat(value.getPitch());
    }

    @Override
    public SBAngleTypeData parse(Object input, Map<String, Object> args) {
        if (input instanceof SBAngleTypeData angle) return angle;
        if (input instanceof float[] arr && arr.length >= 2)
            return new SBAngleTypeData(arr[0], arr[1]);
        if (input instanceof String str) {
            String[] split = str.split(",");
            if (split.length >= 2) {
                try {
                    float yaw = Float.parseFloat(split[0].trim());
                    float pitch = Float.parseFloat(split[1].trim());
                    return new SBAngleTypeData(yaw, pitch);
                } catch (NumberFormatException ignored) {}
            }
        }
        throw new IllegalArgumentException("Cannot parse to SBAngle: " + input);
    }

    @Override
    public Class<SBAngleTypeData> getTypeClass() {
        return SBAngleTypeData.class;
    }

    // Implement SBType's JSON serialization

    @Override
    public SBJsonElementLogic toJson(SBAngleTypeData value) {
        SBJsonArrayData arrData = new SBJsonArrayData();
        arrData.add(new SBJsonPrimitiveData(Float.toString(value.getYaw())));
        arrData.add(new SBJsonPrimitiveData(Float.toString(value.getPitch())));
        return new SBJsonArrayLogic(arrData);
    }

    @Override
    public SBAngleTypeData fromJson(SBJsonElementLogic json) {
        if (json instanceof SBJsonArrayLogic arr && arr.size() >= 2) {
            try {
                float yaw = Float.parseFloat(arr.get(0).getAsString());
                float pitch = Float.parseFloat(arr.get(1).getAsString());
                return new SBAngleTypeData(yaw, pitch);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Invalid float values in SBAngle JSON array");
            }
        }
        throw new IllegalArgumentException("Expected JSON array for SBAngle");
    }

    // === SBMethodResolver Implementation ===

    @Override
    public Set<String> getAvailableMethods() {
        return Set.of("getName", "getTypeClass", "parse", "toJson", "fromJson");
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
            case "toJson" -> {
                SBAngleTypeData value = (SBAngleTypeData) args.get("value");
                yield toJson(value);
            }
            case "fromJson" -> {
                SBJsonElementLogic json = (SBJsonElementLogic) args.get("json");
                yield fromJson(json);
            }
            default -> throw new IllegalArgumentException("Unknown method: " + methodName);
        };
    }
}
