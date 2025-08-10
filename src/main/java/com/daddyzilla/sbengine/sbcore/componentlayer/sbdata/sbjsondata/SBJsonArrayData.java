package com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata;

import java.util.ArrayList;
import java.util.List;

/**
 * Data-only class representing a JSON array consisting of an ordered list of JSON elements.
 */
public class SBJsonArrayData extends SBJsonElementData {

    private final List<SBJsonElementData> elements = new ArrayList<>();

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
