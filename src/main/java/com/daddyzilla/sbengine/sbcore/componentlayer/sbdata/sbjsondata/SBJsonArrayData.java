/**
 * ============================================================
 *  SBEngine - SBJsonArrayData
 * ------------------------------------------------------------
 *  Layer: Component (Data)
 *
 *  Purpose:
 *   • Represents a JSON array in SBEngine’s in-house JSON model.
 *   • Backed by an ordered {@link java.util.List} of
 *     {@link SBJsonElementData} entries.
 *
 *  Responsibilities:
 *   • Store child JSON elements in insertion order.
 *   • Provide data-only accessors to query, add, and manage
 *     array contents.
 *   • Expose a lightweight container for use by logic classes
 *     (e.g., parsing, serialization).
 *
 *  Key Characteristics:
 *   • Immutable type hierarchy: always extends {@link SBJsonElementData}.
 *   • Ordered — preserves element order as in the source JSON.
 *   • Data-only — no parsing, formatting, or I/O logic here.
 *
 *  Typical Lifecycle:
 *   1. Created by the JSON parser during deserialization.
 *   2. Populated with elements (primitives, objects, arrays).
 *   3. Queried or traversed by logic layer classes for higher-level use.
 *
 *  Usage Example:
 *  <pre>{@code
 *  SBJsonArrayData array = new SBJsonArrayData();
 *  array.add(new SBJsonPrimitiveData("hello"));
 *  array.add(new SBJsonPrimitiveData(42));
 *
 *  for (SBJsonElementData el : array.getElements()) {
 *      System.out.println(el);
 *  }
 *  }</pre>
 *
 *  Notes:
 *   • Does not enforce element type uniformity — arrays may mix
 *     objects, arrays, and primitives freely.
 *   • Intended to mirror JSON array semantics exactly.
 * ============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata;

import java.util.ArrayList;
import java.util.List;

/**
 * Data-only class representing a JSON array consisting of an ordered list of JSON elements.
 */
public class SBJsonArrayData extends SBJsonElementData {

    private final List<SBJsonElementData> elements = new ArrayList<>();

    @Override
    public boolean isArray() {
        return true;
    }

    public List<SBJsonElementData> getElements() {
        return elements;
    }

    public int size() {
        return elements.size();
    }

    public void add(SBJsonElementData element) {
        elements.add(element);
    }

    public SBJsonElementData get(int index) {
        return elements.get(index);
    }

    public boolean contains(SBJsonElementData element) {
        return elements.contains(element);
    }

    public void clear() {
        elements.clear();
    }
}
