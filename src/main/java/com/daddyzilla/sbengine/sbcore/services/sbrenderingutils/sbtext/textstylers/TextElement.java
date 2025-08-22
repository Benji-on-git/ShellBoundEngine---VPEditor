/**
 * SBEngine Text System — TextElement
 *
 * Role:
 *   - Represents a unit of styled text in SBEngine’s text pipeline.
 *   - Each TextElement holds plain text, a TextStyleFormatting (color, decorations, events),
 *     and optional child elements for nested formatting.
 *   - Can be serialized to JSON by your text serializers (e.g., SBJsonSerializer).
 *
 * Typical Usage:
 *   - TextElement.text("Hello") for plain text.
 *   - TextElement.text("Hello", style) for styled text.
 *   - Append children to represent complex layouts with mixed styles.
 *   - Used by gradient resolvers, chat/message rendering, and UI overlays.
 *
 * Key Concepts:
 *   - Hierarchical: elements can be nested to form rich, multi-part strings.
 *   - Style-driven: actual rendering is determined by the attached TextStyleFormatting.
 *   - Engine-native: works with SBAccess facades; color names/hex are resolved upstream.
 *
 * Placement:
 *   - Belongs under the sbtext “stylers” package (e.g., sbtext.textstylers),
 *     since it models styled text rather than low-level color utilities.
 *
 * Dependencies:
 *   - TextStyleFormatting (style attributes)
 *   - Text convertors (e.g., MarkupConvertor) that produce TextElements from markup
 */

package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.textstylers;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Represents a styled text SBComponent that supports color, decorations, hover/click events,
 * and nested children. Can be serialized to JSON by SBJsonSerializer.
 */
public class TextElement {

    private String text;
    private TextStyleFormatting style;
    private List<TextElement> children;

    public TextElement(String text) {
        this.text = text;
        this.style = new TextStyleFormatting();
        this.children = new ArrayList<>();
    }

    public TextElement(String text, TextStyleFormatting style) {
        this.text = text;
        this.style = (style != null) ? style : new TextStyleFormatting();
        this.children = new ArrayList<>();
    }

    public String getText() {
        return text;
    }

    public TextStyleFormatting getStyle() {
        return style;
    }

    public void setStyle(TextStyleFormatting style) {
        this.style = (style != null) ? style : new TextStyleFormatting();
    }

    public void setText(String text) {
        this.text = text;
    }

    public List<TextElement> getChildren() {
        return children;
    }

    public void addChild(TextElement child) {
        if (child != null) {
            this.children.add(child);
        }
    }

    public void addChildren(List<TextElement> children) {
        if (children != null) {
            this.children.addAll(children);
        }
    }

    public boolean isEmpty() {
        return (text == null || text.isEmpty()) && children.isEmpty();
    }

    /**
     * Static factory method for simple SBComponent with no style.
     */
    public static TextElement text(String content) {
        return new TextElement(content);
    }

    /**
     * Static factory method for styled SBComponent.
     */
    public static TextElement text(String content, TextStyleFormatting style) {
        return new TextElement(content, style);
    }

    @Override
    public String toString() {
        return "SBSBComponent{text='" + text + "', style=" + style + ", children=" + children.size() + "}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TextElement)) return false;
        TextElement that = (TextElement) o;
        return Objects.equals(text, that.text) &&
               Objects.equals(style, that.style) &&
               Objects.equals(children, that.children);
    }

    @Override
    public int hashCode() {
        return Objects.hash(text, style, children);
    }
}
