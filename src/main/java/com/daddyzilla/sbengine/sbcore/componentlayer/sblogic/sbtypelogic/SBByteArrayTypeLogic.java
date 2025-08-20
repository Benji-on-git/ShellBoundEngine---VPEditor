package com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbtypelogic;

import com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonPrimitiveData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbtypedata.SBByteArrayTypeData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonElementLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonPrimitiveLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.SBTypeInterface;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Map;
import java.util.Set;

public class SBByteArrayTypeLogic implements SBTypeInterface<SBByteArrayTypeData>, SBMethodResolver {

    @Override
    public String getName() {
        return "byte_array";
    }

    @Override
    public SBByteArrayTypeData read(DataInputStream in, Map<String, Object> args) throws IOException {
        int length = (int) args.getOrDefault("length", in.available());
        byte[] bytes = new byte[length];
        in.readFully(bytes);
        return new SBByteArrayTypeData(bytes);
    }

    @Override
    public void write(DataOutputStream out, SBByteArrayTypeData value, Map<String, Object> args) throws IOException {
        out.write(value.value);
    }

    @Override
    public SBByteArrayTypeData parse(Object input, Map<String, Object> args) {
        if (input instanceof byte[] bytes) return new SBByteArrayTypeData(bytes);
        if (input instanceof String str) return new SBByteArrayTypeData(str.getBytes());
        throw new IllegalArgumentException("Cannot parse into SBByteArray: " + input);
    }

    @Override
    public Class<SBByteArrayTypeData> getTypeClass() {
        return SBByteArrayTypeData.class;
    }

    @Override
    public SBByteArrayTypeData fromJson(SBJsonElementLogic json) {
        if (json instanceof SBJsonPrimitiveLogic primitive) {
            String str = primitive.getAsString();
            return new SBByteArrayTypeData(str.getBytes());
        }
        throw new IllegalArgumentException("Invalid JSON element for SBByteArray");
    }

    @Override
    public SBJsonElementLogic toJson(SBByteArrayTypeData value) {
        return new SBJsonPrimitiveLogic(new SBJsonPrimitiveData(new String(value.value)));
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
            case "parse" -> parse(args.get("value"), args);
            case "fromJson" -> fromJson((SBJsonElementLogic) args.get("json"));
            case "toJson" -> toJson((SBByteArrayTypeData) args.get("value"));
            default -> throw new IllegalArgumentException("Unknown method: " + methodName);
        };
    }
}
