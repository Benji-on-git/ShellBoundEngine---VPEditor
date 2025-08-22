/**
 * ===============================================================
 *  SBEngine - SBShortTypeLogic
 * ===============================================================
 *  Layer: Component (Logic) — SBType
 *
 *  Purpose
 *  -------
 *  Implements the SBEngine "short" primitive type:
 *   • Binary I/O (read/write) via DataInputStream/DataOutputStream
 *   • Parsing from Object inputs (Short, Number, String)
 *   • JSON bridge using SBJson* wrappers
 *   • Reflection-style dynamic invocation (SBMethodResolver)
 *
 *  Responsibilities
 *  ----------------
 *  • Define the registered type name: "short"
 *  • Provide strict conversions: parse(), fromJson(), toJson()
 *  • Expose metadata: getTypeClass()
 *  • Support runtime dispatch through getAvailableMethods()/invoke()
 *
 *  Notes
 *  -----
 *  • String parsing uses Java's Short.parseShort()
 *  • JSON form is a primitive stringified short (e.g., "123")
 * ===============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbtypelogic;

import com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonPrimitiveData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbtypedata.SBShortTypeData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonElementLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonPrimitiveLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.SBTypeInterface;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Map;
import java.util.Set;

/**
 * Logic for SBShort, handling read/write/parse/JSON and dynamic method resolution.
 */
public class SBShortTypeLogic implements SBTypeInterface<SBShortTypeData>, SBMethodResolver {

    @Override
    public String getName() {
        return "short";
    }

    @Override
    public SBShortTypeData read(DataInputStream in, Map<String, Object> args) throws IOException {
        return new SBShortTypeData(in.readShort());
    }

    @Override
    public void write(DataOutputStream out, SBShortTypeData value, Map<String, Object> args) throws IOException {
        out.writeShort(value.value);
    }

    @Override
    public SBShortTypeData parse(Object input, Map<String, Object> args) {
        if (input instanceof Short s) return new SBShortTypeData(s);
        if (input instanceof Number n) return new SBShortTypeData(n.shortValue());
        if (input instanceof String str) return new SBShortTypeData(Short.parseShort(str));
        throw new IllegalArgumentException("Cannot parse into SBShort: " + input);
    }

    @Override
    public Class<SBShortTypeData> getTypeClass() {
        return SBShortTypeData.class;
    }

    @Override
    public SBShortTypeData fromJson(SBJsonElementLogic json) {
        if (json instanceof SBJsonPrimitiveLogic primitive) {
            return new SBShortTypeData(Short.parseShort(primitive.getAsString()));
        }
        throw new IllegalArgumentException("Invalid JSON element for SBShort");
    }

    @Override
    public SBJsonElementLogic toJson(SBShortTypeData value) {
        return new SBJsonPrimitiveLogic(new SBJsonPrimitiveData(Short.toString(value.value)));
    }

    // === SBMethodResolver Implementation ===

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
            case "toJson" -> toJson((SBShortTypeData) args.get("value"));
            default -> throw new IllegalArgumentException("Unknown method: " + method);
        };
    }
}
