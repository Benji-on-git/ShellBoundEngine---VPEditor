package com.daddyzilla.sbengine.sbcore.services.sbcolor.engine;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Represents a styled text SBComponent that supports color, decorations, hover/click events,
 * and nested children. Can be serialized to JSON by SBJsonSerializer.
 */
public class SBComponent {

    private String text;
    private SBStyle style;
    private List<SBComponent> children;

    public SBComponent(String text) {
        this.text = text;
        this.style = new SBStyle();
        this.children = new ArrayList<>();
    }

    public SBComponent(String text, SBStyle style) {
        this.text = text;
        this.style = (style != null) ? style : new SBStyle();
        this.children = new ArrayList<>();
    }

    public String getText() {
        return text;
    }

    public SBStyle getStyle() {
        return style;
    }

    public void setStyle(SBStyle style) {
        this.style = (style != null) ? style : new SBStyle();
    }

    public void setText(String text) {
        this.text = text;
    }

    public List<SBComponent> getChildren() {
        return children;
    }

    public void addChild(SBComponent child) {
        if (child != null) {
            this.children.add(child);
        }
    }

    public void addChildren(List<SBComponent> children) {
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
    public static SBComponent text(String content) {
        return new SBComponent(content);
    }

    /**
     * Static factory method for styled SBComponent.
     */
    public static SBComponent text(String content, SBStyle style) {
        return new SBComponent(content, style);
    }

    @Override
    public String toString() {
        return "SBSBComponent{text='" + text + "', style=" + style + ", children=" + children.size() + "}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SBComponent)) return false;
        SBComponent that = (SBComponent) o;
        return Objects.equals(text, that.text) &&
               Objects.equals(style, that.style) &&
               Objects.equals(children, that.children);
    }

    @Override
    public int hashCode() {
        return Objects.hash(text, style, children);
    }
}
