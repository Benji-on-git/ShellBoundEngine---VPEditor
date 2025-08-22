/**
 * SBEngine Text System — TextStyleBuilder
 *
 * Role:
 *   - Fluent builder for constructing styled TextElement trees.
 *   - Provides chainable methods for setting styles (color, bold, italic, etc.)
 *     and for appending text or child elements.
 *   - Reduces boilerplate when creating multi-part styled text messages.
 *
 * Typical Usage:
 *   TextElement message = new TextStyleBuilder("Hello")
 *       .color("#FF0000").bold(true)
 *       .append(" world").italic(true)
 *       .build();
 *
 * Key Concepts:
 *   - Works with TextStyleFormatting: all style options are applied at build time.
 *   - Children are nested under the root element, forming a hierarchy.
 *   - Can mix plain text, styled elements, and lists of elements seamlessly.
 *
 * Placement:
 *   - Belongs in the `sbtext.textstylers` package, alongside TextElement
 *     and TextStyleFormatting.
 *
 * Dependencies:
 *   - TextElement (text node)
 *   - TextStyleFormatting (style attributes)
 */

package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.textstylers;

import java.util.ArrayList;
import java.util.List;

/**
 * A fluent builder for creating SBComponents with styling and nested children.
 */
public class TextStyleBuilder {

    private final String text;
    private final TextStyleFormatting style;
    private final List<TextElement> children;

    /**
     * Default constructor: starts with empty text and base style.
     */
    public TextStyleBuilder() {
        this.text = "";
        this.style = new TextStyleFormatting();
        this.children = new ArrayList<>();
    }

    /**
     * Initializes a builder with root text.
     */
    public TextStyleBuilder(String text) {
        this.text = text != null ? text : "";
        this.style = new TextStyleFormatting();
        this.children = new ArrayList<>();
    }

    public TextStyleBuilder color(String hex) {
        style.setHexColor(hex);
        return this;
    }

    public TextStyleBuilder bold(boolean value) {
        style.setBold(value);
        return this;
    }

    public TextStyleBuilder italic(boolean value) {
        style.setItalic(value);
        return this;
    }

    public TextStyleBuilder underlined(boolean value) {
        style.setUnderlined(value);
        return this;
    }

    public TextStyleBuilder strikethrough(boolean value) {
        style.setStrikethrough(value);
        return this;
    }

    public TextStyleBuilder obfuscated(boolean value) {
        style.setObfuscated(value);
        return this;
    }

    public TextStyleBuilder click(String action, String value) {
        style.setClickEvent(action, value);
        return this;
    }

    public TextStyleBuilder hover(String action, String value) {
        style.setHoverEvent(action, value);
        return this;
    }

    /**
     * Appends a single component to the builder.
     */
    public TextStyleBuilder append(TextElement component) {
        if (component != null) {
            children.add(component); // ✅ Correct: one component
        }
        return this;
    }

    /**
     * Appends a list of components to the builder.
     */
    public TextStyleBuilder append(List<TextElement> components) {
        if (components != null && !components.isEmpty()) {
            children.addAll(components); // ✅ Correct: list of components
        }
        return this;
    }

    /**
     * Appends a string as a new SBComponent using the current style.
     */
    public TextStyleBuilder append(String childText) {
        if (childText != null && !childText.isEmpty()) {
            children.add(new TextElement(childText, style.copy())); // ✅ Correct: styled string
        }
        return this;
    }

    /**
     * Builds the final component, with children merged under the root.
     */
    public TextElement build() {
        TextElement base = new TextElement(text, style.copy());
        base.addChildren(children); // ✅ Valid list
        return base;
    }
}
