/**
 * ===============================================================
 *  SBEngine - SBIntTypeLogic
 * ===============================================================
 *  Layer: Component (Logic) — SBType
 *
 *  Purpose
 *  -------
 *  Provides logic for SBEngine's "int" type:
 *   • Encapsulates primitive integer handling
 *   • Supports serialization to/from binary streams
 *   • Parses from Java objects (Integer, Number, String)
 *   • Converts to/from SBJson representation
 *   • Exposes reflection-style runtime methods
 *
 *  Responsibilities
 *  ----------------
 *  • Define "int" as a registered SBType
 *  • Manage serialization/deserialization via DataInput/Output
 *  • Parse generic inputs into SBIntTypeData
 *  • Bridge JSON <-> SBIntTypeData
 *  • Provide dynamic resolution with SBMethodResolver ("isZero", etc.)
 * ===============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbtypelogic;

import com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonPrimitiveData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbtypedata.SBIntTypeData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonElementLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonPrimitiveLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.SBTypeInterface;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Map;
import java.util.Set;

/**
 * Logic type for SBInt, handles serialization, parsing, JSON, and dynamic resolution.
 */
public class SBIntTypeLogic implements SBTypeInterface<SBIntTypeData>, SBMethodResolver {

    @Override
    public String getName() {
        return "int";
    }

    @Override
    public SBIntTypeData read(DataInputStream in, Map<String, Object> args) throws IOException {
        return new SBIntTypeData(in.readInt());
    }

    @Override
    public void write(DataOutputStream out, SBIntTypeData value, Map<String, Object> args) throws IOException {
        out.writeInt(value.value);
    }

    @Override
    public SBIntTypeData parse(Object input, Map<String, Object> args) {
        if (input instanceof Integer i) return new SBIntTypeData(i);
        if (input instanceof Number n) return new SBIntTypeData(n.intValue());
        if (input instanceof String s) return new SBIntTypeData(Integer.parseInt(s));
        throw new IllegalArgumentException("Cannot parse into SBInt: " + input);
    }

    @Override
    public Class<SBIntTypeData> getTypeClass() {
        return SBIntTypeData.class;
    }

    @Override
    public SBIntTypeData fromJson(SBJsonElementLogic json) {
        if (json instanceof SBJsonPrimitiveLogic primitive) {
            return new SBIntTypeData(Integer.parseInt(primitive.getAsString()));
        }
        throw new IllegalArgumentException("Invalid JSON element for SBInt");
    }

    @Override
    public SBJsonElementLogic toJson(SBIntTypeData value) {
        return new SBJsonPrimitiveLogic(new SBJsonPrimitiveData(Integer.toString(value.value)));
    }

    // === SBMethodResolver ===

    @Override
    public Set<String> getAvailableMethods() {
        return Set.of("getName", "getTypeClass", "parse", "fromJson", "toJson", "isZero");
    }

    @Override
    public Object invoke(String methodName, Map<String, Object> args) {
        return switch (methodName) {
            case "getName" -> getName();
            case "getTypeClass" -> getTypeClass();
            case "parse" -> parse(args.get("input"), args);
            case "fromJson" -> fromJson((SBJsonElementLogic) args.get("json"));
            case "toJson" -> toJson((SBIntTypeData) args.get("value"));
            case "isZero" -> {
                Object val = args.get("input");
                if (val instanceof SBIntTypeData sbInt) yield sbInt.value == 0;
                yield false;
            }
            default -> throw new IllegalArgumentException("Unknown method: " + methodName);
        };
    }
}
