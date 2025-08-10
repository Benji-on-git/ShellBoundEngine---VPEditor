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
