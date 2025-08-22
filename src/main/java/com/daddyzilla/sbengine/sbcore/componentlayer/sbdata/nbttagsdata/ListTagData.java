/**
 * ============================================================
 *  SBEngine – ListTagData
 * ============================================================
 *  Layer: Component / SBData / NBT Tags
 *
 *  Purpose
 *  -------
 *  Raw data holder for NBT list tags. A list tag stores a
 *  homogeneous collection of unnamed elements, all of the
 *  same type, in sequential order.
 *
 *  What it defines
 *  ---------------
 *  • {@code name}        – optional identifier for the tag (may be null).
 *  • {@code elements}    – backing {@link ArrayList} of child elements,
 *                          stored as {@link Object} in the pure data layer.
 *  • {@code elementType} – type ID of contained elements (as a byte),
 *                          e.g. NBT TagType.BYTE, INT, STRING, etc.
 *
 *  Constructors
 *  ------------
 *  • {@link #ListTagData()}  
 *    Creates an empty list with elementType=0 (TagType.END).
 *
 *  • {@link #ListTagData(byte)}  
 *    Creates a nameless list with the given element type.
 *
 *  • {@link #ListTagData(String, byte)}  
 *    Creates a named list with the given element type.
 *
 *  • {@link #ListTagData(String, byte, List)}  
 *    Creates a named list initialized with the given type and elements.
 *    Null element lists are ignored (no-op).
 *
 *  Accessors
 *  ---------
 *  • {@link #getName()} / {@link #setName(String)}  
 *    Retrieve or update the tag name.
 *
 *  • {@link #getElements()} / {@link #setElements(List)}  
 *    Retrieve the live backing list of elements, or replace its contents.
 *
 *  • {@link #getElementType()} / {@link #setElementType(byte)}  
 *    Retrieve or update the stored element type ID.
 *
 *  When to use
 *  -----------
 *  Use this class strictly as the raw storage container in the sbdata
 *  layer. All logic (validation, serialization, typed access, iteration
 *  helpers) should be implemented in the corresponding logic class
 *  (e.g. {@code ListTagLogic}).
 *
 *  Rationale
 *  ---------
 *  Provides a lightweight, data-only representation of list tags,
 *  ensuring separation of storage (sbdata) from operational logic
 *  (sblogic). This design keeps persistence, cache, and inspection
 *  clean and flexible while preserving type information.
 * ============================================================
 */


package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.nbttagsdata;

import java.util.ArrayList;
import java.util.List;

/**
 * Raw data-only NBT tag for lists of NBT elements of the same type.
 */
public class ListTagData {
    private String name;
    private final List<Object> elements = new ArrayList<>(); // Use Object for pure data layer
    private byte elementType;

    public ListTagData() {
        this.elementType = 0; // TagType.END id
    }

    public ListTagData(byte elementType) {
        this.elementType = elementType;
    }

    public ListTagData(String name, byte elementType) {
        this.name = name;
        this.elementType = elementType;
    }

    public ListTagData(String name, byte elementType, List<Object> elements) {
        this.name = name;
        this.elementType = elementType;
        if (elements != null) {
            this.elements.addAll(elements);
        }
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<Object> getElements() {
        return elements;
    }

    public void setElements(List<Object> newElements) {
        elements.clear();
        if (newElements != null) {
            elements.addAll(newElements);
        }
    }

    public byte getElementType() {
        return elementType;
    }

    public void setElementType(byte elementType) {
        this.elementType = elementType;
    }
}
