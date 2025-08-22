/**
 * ===============================================================
 *  SBEngine - SBJsonPrimitiveLogic
 * ===============================================================
 *  Layer: Component (Logic) — SBJson
 *
 *  Purpose
 *  -------
 *  Logic wrapper for SBJsonPrimitiveData providing safe handling
 *  and conversion of primitive JSON values (string, number, 
 *  boolean, null).
 *
 *  Responsibilities
 *  ----------------
 *  • Wrap raw primitive values and allow safe mutation
 *  • Identify primitive type (number, boolean, string, null)
 *  • Provide typed accessors (int, long, double, boolean, string)
 *  • Handle safe parsing with error handling
 *  • Serialize primitives with proper escaping and JSON compliance
 *  • Expose methods dynamically via SBMethodResolver
 * ===============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic;

import com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonPrimitiveData;

import java.util.Map;
import java.util.Set;

/**
 * Logic wrapper for JSON primitive values.
 */
public class SBJsonPrimitiveLogic extends SBJsonElementLogic
        implements SBMethodResolver, SBJsonSerializableLogic {

    private final SBJsonPrimitiveData data;

    // === Logic Constructors – delegate to Data ===

    public SBJsonPrimitiveLogic(String value) {
        this.data = new SBJsonPrimitiveData(value);
    }

    public SBJsonPrimitiveLogic(int value) {
        this.data = new SBJsonPrimitiveData(value);
    }

    public SBJsonPrimitiveLogic(long value) {
        this.data = new SBJsonPrimitiveData(value);
    }

    public SBJsonPrimitiveLogic(double value) {
        this.data = new SBJsonPrimitiveData(value);
    }

    public SBJsonPrimitiveLogic(boolean value) {
        this.data = new SBJsonPrimitiveData(value);
    }

    public SBJsonPrimitiveLogic(byte value) {
        this.data = new SBJsonPrimitiveData(value);
    }

    public SBJsonPrimitiveLogic(SBJsonPrimitiveData data) {
        this.data = data;
    }

    public static SBJsonPrimitiveLogic of(String value) {
        return new SBJsonPrimitiveLogic(value);
    }

    public String getValue() {
        return data.getValue();
    }

    public void setValue(String value) {
        data.setValue(value);
    }

    public boolean isNumber() {
        try {
            Double.parseDouble(getValue());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public boolean isBoolean() {
        String val = getValue().toLowerCase();
        return "true".equals(val) || "false".equals(val);
    }

    public boolean isString() {
        return !isNumber() && !isBoolean() && !"null".equalsIgnoreCase(getValue());
    }

    @Override
    public String getAsString() {
        return getValue();
    }

    @Override
    public boolean getAsBoolean() {
        return Boolean.parseBoolean(getValue());
    }

    public int getAsInt() {
        try {
            return Integer.parseInt(getValue());
        } catch (NumberFormatException e) {
            throw new UnsupportedOperationException("Value cannot be converted to int: " + getValue());
        }
    }

    public long getAsLong() {
        try {
            return Long.parseLong(getValue());
        } catch (NumberFormatException e) {
            throw new UnsupportedOperationException("Value cannot be converted to long: " + getValue());
        }
    }

    @Override
    public double getAsDouble() {
        try {
            return Double.parseDouble(getValue());
        } catch (NumberFormatException e) {
            throw new UnsupportedOperationException("Value cannot be converted to double: " + getValue());
        }
    }

    @Override
    public String toJsonString() {
        String val = getValue();
        if ("null".equalsIgnoreCase(val) || "true".equalsIgnoreCase(val) || "false".equalsIgnoreCase(val)) {
            return val.toLowerCase();
        }
        return "\"" + escape(val) + "\"";
    }

    private static String escape(String s) {
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    @Override
    public SBJsonPrimitiveData getData() {
        return data;
    }

    @Override
    public Set<String> getAvailableMethods() {
        return Set.of(
            "getAsString",
            "getAsBoolean",
            "getAsInt",
            "getAsLong",
            "getAsDouble",
            "isNumber",
            "isBoolean",
            "isString",
            "toString"
        );
    }

    @Override
    public Object invoke(String methodName, Map<String, Object> args) {
        return switch (methodName) {
            case "getAsString" -> getAsString();
            case "getAsBoolean" -> getAsBoolean();
            case "getAsInt" -> getAsInt();
            case "getAsLong" -> getAsLong();
            case "getAsDouble" -> getAsDouble();
            case "isNumber" -> isNumber();
            case "isBoolean" -> isBoolean();
            case "isString" -> isString();
            case "toString" -> toJsonString();
            default -> throw new IllegalArgumentException("Unknown method: " + methodName);
        };
    }
}
