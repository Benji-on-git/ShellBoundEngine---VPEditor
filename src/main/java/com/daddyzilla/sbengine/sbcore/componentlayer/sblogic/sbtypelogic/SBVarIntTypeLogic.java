package com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbtypelogic;

import com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonPrimitiveData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonElementLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonPrimitiveLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryInterface.SBTypeInterface;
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
