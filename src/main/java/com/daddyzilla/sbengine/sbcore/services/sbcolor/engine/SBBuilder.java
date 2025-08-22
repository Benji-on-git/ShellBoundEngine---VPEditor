package com.daddyzilla.sbengine.sbcore.services.sbcolor.engine;

import java.util.ArrayList;
import java.util.List;

/**
 * A fluent builder for creating SBComponents with styling and nested children.
 */
public class SBBuilder {

    private final String text;
    private final SBStyle style;
    private final List<SBComponent> children;

    /**
     * Default constructor: starts with empty text and base style.
     */
    public SBBuilder() {
        this.text = "";
        this.style = new SBStyle();
        this.children = new ArrayList<>();
    }

    /**
     * Initializes a builder with root text.
     */
    public SBBuilder(String text) {
        this.text = text != null ? text : "";
        this.style = new SBStyle();
        this.children = new ArrayList<>();
    }

    public SBBuilder color(String hex) {
        style.setHexColor(hex);
        return this;
    }

    public SBBuilder bold(boolean value) {
        style.setBold(value);
        return this;
    }

    public SBBuilder italic(boolean value) {
        style.setItalic(value);
        return this;
    }

    public SBBuilder underlined(boolean value) {
        style.setUnderlined(value);
        return this;
    }

    public SBBuilder strikethrough(boolean value) {
        style.setStrikethrough(value);
        return this;
    }

    public SBBuilder obfuscated(boolean value) {
        style.setObfuscated(value);
        return this;
    }

    public SBBuilder click(String action, String value) {
        style.setClickEvent(action, value);
        return this;
    }

    public SBBuilder hover(String action, String value) {
        style.setHoverEvent(action, value);
        return this;
    }

    /**
     * Appends a single component to the builder.
     */
    public SBBuilder append(SBComponent component) {
        if (component != null) {
            children.add(component); // ✅ Correct: one component
        }
        return this;
    }

    /**
     * Appends a list of components to the builder.
     */
    public SBBuilder append(List<SBComponent> components) {
        if (components != null && !components.isEmpty()) {
            children.addAll(components); // ✅ Correct: list of components
        }
        return this;
    }

    /**
     * Appends a string as a new SBComponent using the current style.
     */
    public SBBuilder append(String childText) {
        if (childText != null && !childText.isEmpty()) {
            children.add(new SBComponent(childText, style.copy())); // ✅ Correct: styled string
        }
        return this;
    }

    /**
     * Builds the final component, with children merged under the root.
     */
    public SBComponent build() {
        SBComponent base = new SBComponent(text, style.copy());
        base.addChildren(children); // ✅ Valid list
        return base;
    }
}
