package com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbtypelogic;

import com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonPrimitiveData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbtypedata.SBLongArray;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonElementLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonPrimitiveLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.SBTypeInterface;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;

/**
 * Logic for SBLongArray with optional dynamic length via args.
 */
public class SBLongArrayTypeLogic implements SBTypeInterface<SBLongArray>, SBMethodResolver {

    @Override
    public String getName() {
        return "long_array";
    }

    @Override
    public SBLongArray read(DataInputStream in, Map<String, Object> args) throws IOException {
        int length = (int) args.getOrDefault("length", in.readInt());
        long[] data = new long[length];
        for (int i = 0; i < length; i++) {
            data[i] = in.readLong();
        }
        return new SBLongArray(data);
    }

    @Override
    public void write(DataOutputStream out, SBLongArray value, Map<String, Object> args) throws IOException {
        out.writeInt(value.value.length);
        for (long v : value.value) {
            out.writeLong(v);
        }
    }

    @Override
    public SBLongArray parse(Object input, Map<String, Object> args) {
        if (input instanceof long[] longs) return new SBLongArray(longs);
        if (input instanceof String str) {
            String[] tokens = str.split(",");
            long[] parsed = Arrays.stream(tokens)
                    .map(String::trim)
                    .mapToLong(Long::parseLong)
                    .toArray();
            return new SBLongArray(parsed);
        }
        throw new IllegalArgumentException("Cannot parse into SBLongArray: " + input);
    }

    @Override
    public Class<SBLongArray> getTypeClass() {
        return SBLongArray.class;
    }

    @Override
    public SBLongArray fromJson(SBJsonElementLogic json) {
        if (json instanceof SBJsonPrimitiveLogic primitive) {
            return parse(primitive.getAsString(), Map.of());
        }
        throw new IllegalArgumentException("Invalid JSON element for SBLongArray");
    }

    @Override
    public SBJsonElementLogic toJson(SBLongArray value) {
        String csv = Arrays.toString(value.value).replaceAll("[\\[\\]\\s]", "");
        return new SBJsonPrimitiveLogic(new SBJsonPrimitiveData(csv));
    }

    // === SBMethodResolver ===

    @Override
    public Set<String> getAvailableMethods() {
        return Set.of("getName", "getTypeClass", "parse", "fromJson", "toJson", "length");
    }

    @Override
    public Object invoke(String methodName, Map<String, Object> args) {
        return switch (methodName) {
            case "getName" -> getName();
            case "getTypeClass" -> getTypeClass();
            case "parse" -> parse(args.get("input"), args);
            case "fromJson" -> fromJson((SBJsonElementLogic) args.get("json"));
            case "toJson" -> toJson((SBLongArray) args.get("value"));
            case "length" -> {
                Object val = args.get("input");
                if (val instanceof SBLongArray arr) yield arr.value.length;
                yield -1;
            }
            default -> throw new IllegalArgumentException("Unknown method: " + methodName);
        };
    }
}
