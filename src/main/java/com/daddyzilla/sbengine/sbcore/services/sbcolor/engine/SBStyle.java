package com.daddyzilla.sbengine.sbcore.services.sbcolor.engine;

import java.util.Objects;

public class SBStyle {

    private String colorHex;
    private boolean bold;
    private boolean italic;
    private boolean underlined;
    private boolean strikethrough;
    private boolean obfuscated;

    private boolean borderEnabled = false;
    private String borderColorHex = "#000000";

    private String clickAction;
    private String clickValue;
    private String hoverAction;
    private String hoverValue;

    private int offsetX = 0;
    private int offsetY = 0;

    public SBStyle() {}

    public SBStyle(String colorHex) {
        this.colorHex = colorHex;
    }

    public static SBStyle of() {
        return new SBStyle();
    }

    public static SBStyle of(String colorHex) {
        return new SBStyle(colorHex);
    }

    public String getColor() {
        return colorHex;
    }

    public SBStyle color(String colorHex) {
        this.colorHex = colorHex;
        return this;
    }

    public SBStyle setHexColor(String hex) {
        this.colorHex = hex;
        return this;
    }

    // ✅ NEW: Required by generator/markup translator
    public SBStyle setColor(String hex) {
        this.colorHex = hex;
        return this;
    }

    public boolean isBold() {
        return bold;
    }

    public SBStyle bold(boolean bold) {
        this.bold = bold;
        return this;
    }

    public SBStyle setBold(boolean bold) {
        this.bold = bold;
        return this;
    }

    public boolean isItalic() {
        return italic;
    }

    public SBStyle italic(boolean italic) {
        this.italic = italic;
        return this;
    }

    public SBStyle setItalic(boolean italic) {
        this.italic = italic;
        return this;
    }

    public boolean isUnderlined() {
        return underlined;
    }

    public SBStyle underlined(boolean underlined) {
        this.underlined = underlined;
        return this;
    }

    public SBStyle setUnderlined(boolean underlined) {
        this.underlined = underlined;
        return this;
    }

    public boolean isStrikethrough() {
        return strikethrough;
    }

    public SBStyle strikethrough(boolean strikethrough) {
        this.strikethrough = strikethrough;
        return this;
    }

    public SBStyle setStrikethrough(boolean strikethrough) {
        this.strikethrough = strikethrough;
        return this;
    }

    public boolean isObfuscated() {
        return obfuscated;
    }

    public SBStyle obfuscated(boolean obfuscated) {
        this.obfuscated = obfuscated;
        return this;
    }

    public SBStyle setObfuscated(boolean obfuscated) {
        this.obfuscated = obfuscated;
        return this;
    }

    public boolean isBorderEnabled() {
        return borderEnabled;
    }

    public SBStyle border(boolean enabled) {
        this.borderEnabled = enabled;
        return this;
    }

    public SBStyle setBorderEnabled(boolean enabled) {
        this.borderEnabled = enabled;
        return this;
    }

    public String getBorderColor() {
        return borderColorHex;
    }

    public SBStyle borderColor(String borderColorHex) {
        this.borderColorHex = borderColorHex;
        return this;
    }

    public SBStyle setBorderColor(String hex) {
        this.borderColorHex = hex;
        return this;
    }

    public String getClickAction() {
        return clickAction;
    }

    public String getClickValue() {
        return clickValue;
    }

    public SBStyle click(String action, String value) {
        this.clickAction = action;
        this.clickValue = value;
        return this;
    }

    public SBStyle setClickEvent(String action, String value) {
        this.clickAction = action;
        this.clickValue = value;
        return this;
    }

    public String getHoverAction() {
        return hoverAction;
    }

    public String getHoverValue() {
        return hoverValue;
    }

    public SBStyle hover(String action, String value) {
        this.hoverAction = action;
        this.hoverValue = value;
        return this;
    }

    public SBStyle setHoverEvent(String action, String value) {
        this.hoverAction = action;
        this.hoverValue = value;
        return this;
    }

    public int getOffsetX() {
        return offsetX;
    }

    public SBStyle setOffsetX(int offsetX) {
        this.offsetX = offsetX;
        return this;
    }

    public int getOffsetY() {
        return offsetY;
    }

    public SBStyle setOffsetY(int offsetY) {
        this.offsetY = offsetY;
        return this;
    }

    public SBStyle offset(int x, int y) {
        this.offsetX = x;
        this.offsetY = y;
        return this;
    }

    public SBStyle copy() {
        return new SBStyle(this.colorHex)
                .setBold(this.bold)
                .setItalic(this.italic)
                .setUnderlined(this.underlined)
                .setStrikethrough(this.strikethrough)
                .setObfuscated(this.obfuscated)
                .setBorderEnabled(this.borderEnabled)
                .setBorderColor(this.borderColorHex)
                .setClickEvent(this.clickAction, this.clickValue)
                .setHoverEvent(this.hoverAction, this.hoverValue)
                .setOffsetX(this.offsetX)
                .setOffsetY(this.offsetY);
    }

    @Override
    public String toString() {
        return "SBStyle{" +
                "color='" + colorHex + '\'' +
                ", bold=" + bold +
                ", italic=" + italic +
                ", underline=" + underlined +
                ", strikethrough=" + strikethrough +
                ", obfuscated=" + obfuscated +
                ", borderEnabled=" + borderEnabled +
                ", borderColor='" + borderColorHex + '\'' +
                ", click=" + clickAction + ":" + clickValue +
                ", hover=" + hoverAction + ":" + hoverValue +
                ", offset=(" + offsetX + "," + offsetY + ")" +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SBStyle)) return false;
        SBStyle sbStyle = (SBStyle) o;
        return bold == sbStyle.bold &&
                italic == sbStyle.italic &&
                underlined == sbStyle.underlined &&
                strikethrough == sbStyle.strikethrough &&
                obfuscated == sbStyle.obfuscated &&
                borderEnabled == sbStyle.borderEnabled &&
                offsetX == sbStyle.offsetX &&
                offsetY == sbStyle.offsetY &&
                Objects.equals(colorHex, sbStyle.colorHex) &&
                Objects.equals(borderColorHex, sbStyle.borderColorHex) &&
                Objects.equals(clickAction, sbStyle.clickAction) &&
                Objects.equals(clickValue, sbStyle.clickValue) &&
                Objects.equals(hoverAction, sbStyle.hoverAction) &&
                Objects.equals(hoverValue, sbStyle.hoverValue);
    }

    @Override
    public int hashCode() {
        return Objects.hash(colorHex, bold, italic, underlined, strikethrough,
                obfuscated, borderEnabled, borderColorHex, clickAction, clickValue, hoverAction, hoverValue, offsetX, offsetY);
    }
}
