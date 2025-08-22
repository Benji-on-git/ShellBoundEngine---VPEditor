/**
 * ============================================================
 *  SBEngine - SBJsonElementData (Abstract)
 * ------------------------------------------------------------
 *  Layer: Component (Data) — JSON Model
 *
 *  Purpose:
 *   • Abstract base for every JSON data node in SBEngine
 *     (objects, arrays, primitives).
 *   • Provides type-guarded accessors and identity checks.
 *   • Contains no parsing/serialization or business logic.
 *
 *  Design:
 *   • Subclasses must override the relevant type predicates:
 *       - {@link #isPrimitive()}, {@link #isObject()}, {@link #isArray()}
 *   • Subclasses should override the matching getters:
 *       - Primitive nodes override {@code getAsString/int/long/float/double/boolean}
 *       - Object/Array nodes typically do not override primitive getters.
 *   • Default getters throw {@link UnsupportedOperationException} with a
 *     clear message when called for an incompatible node type.
 *
 *  Usage:
 *   • Prefer checking identity before calling a getter:
 *       <pre>{@code
 *       if (node.isPrimitive()) {
 *           String s = node.getAsString();
 *       }
 *       }</pre>
 *   • Logic/Facade layers may provide safe wrappers (e.g., optional accessors)
 *     to avoid exceptions in loose flows.
 *
 *  Notes:
 *   • This class is data-only; parsing/writing lives in logic/serializer layers.
 *   • Thread-safety: instances are typically treated as immutable after build.
 * ============================================================
 */

package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata;

/**
 * Abstract base class for all JSON element types.
 * Provides type-safe accessors and identity checks.
 * No logic or serialization should exist here.
 */
public abstract class SBJsonElementData {

    /** @return this value as a String, or throws if not a primitive string-like node. */
    public String getAsString() {
        throw unsupported("String");
    }

    /** @return this value as an int, or throws if not a numeric primitive. */
    public int getAsInt() {
        throw unsupported("int");
    }

    /** @return this value as a long, or throws if not a numeric primitive. */
    public long getAsLong() {
        throw unsupported("long");
    }

    /** @return this value as a float, or throws if not a numeric primitive. */
    public float getAsFloat() {
        throw unsupported("float");
    }

    /** @return this value as a double, or throws if not a numeric primitive. */
    public double getAsDouble() {
        throw unsupported("double");
    }

    /** @return this value as a boolean, or throws if not a boolean primitive. */
    public boolean getAsBoolean() {
        throw unsupported("boolean");
    }

    /** @return true if this node is a primitive (number/string/boolean/null). */
    public boolean isPrimitive() {
        return false;
    }

    /** @return true if this node is an object (key/value map). */
    public boolean isObject() {
        return false;
    }

    /** @return true if this node is an array (ordered list). */
    public boolean isArray() {
        return false;
    }

    private UnsupportedOperationException unsupported(String targetType) {
        return new UnsupportedOperationException(
            getClass().getSimpleName() + " cannot be converted to " + targetType
        );
    }
}
