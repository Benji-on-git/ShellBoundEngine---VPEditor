/**
 * SBEngine Text System — TextStyleFormatting
 *
 * Role:
 *   - Represents the visual and interactive style of an SBComponent.
 *   - Contains color (hex), text decorations (bold, italic, underline, etc.),
 *     optional border info, layout offsets, and interactive click/hover events.
 *   - Designed as a value object: fluent setters, copyable, and comparable.
 *
 * Typical Usage:
 *   SBStyle style = SBStyle.of("#FF0000")
 *       .bold(true).italic(true)
 *       .hover("show_text", "tooltip")
 *       .click("run_command", "/say hello");
 *
 * Key Concepts:
 *   - Pure styling: no text content (that belongs in SBComponent).
 *   - Chainable API for convenient construction.
 *   - Copy-safe: .copy() creates an independent duplicate.
 *   - Serializable via SBJsonSerializer for persistence or network transfer.
 *
 * Placement:
 *   - Belongs in `sbtext` alongside SBComponent and SBBuilder.
 *   - Current location in `sbcolor` is misleading, since it extends beyond color.
 *
 * Dependencies:
 *   - Independent: only uses basic Java types (String, boolean, int).
 *   - Consumed by TextStyleBuilder and TextElement.
 */


package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.textstylers;

import java.util.Objects;

public class TextStyleFormatting {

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

    public TextStyleFormatting() {}

    public TextStyleFormatting(String colorHex) {
        this.colorHex = colorHex;
    }

    public static TextStyleFormatting of() {
        return new TextStyleFormatting();
    }

    public static TextStyleFormatting of(String colorHex) {
        return new TextStyleFormatting(colorHex);
    }

    public String getColor() {
        return colorHex;
    }

    public TextStyleFormatting color(String colorHex) {
        this.colorHex = colorHex;
        return this;
    }

    public TextStyleFormatting setHexColor(String hex) {
        this.colorHex = hex;
        return this;
    }

    // ✅ NEW: Required by generator/markup translator
    public TextStyleFormatting setColor(String hex) {
        this.colorHex = hex;
        return this;
    }

    public boolean isBold() {
        return bold;
    }

    public TextStyleFormatting bold(boolean bold) {
        this.bold = bold;
        return this;
    }

    public TextStyleFormatting setBold(boolean bold) {
        this.bold = bold;
        return this;
    }

    public boolean isItalic() {
        return italic;
    }

    public TextStyleFormatting italic(boolean italic) {
        this.italic = italic;
        return this;
    }

    public TextStyleFormatting setItalic(boolean italic) {
        this.italic = italic;
        return this;
    }

    public boolean isUnderlined() {
        return underlined;
    }

    public TextStyleFormatting underlined(boolean underlined) {
        this.underlined = underlined;
        return this;
    }

    public TextStyleFormatting setUnderlined(boolean underlined) {
        this.underlined = underlined;
        return this;
    }

    public boolean isStrikethrough() {
        return strikethrough;
    }

    public TextStyleFormatting strikethrough(boolean strikethrough) {
        this.strikethrough = strikethrough;
        return this;
    }

    public TextStyleFormatting setStrikethrough(boolean strikethrough) {
        this.strikethrough = strikethrough;
        return this;
    }

    public boolean isObfuscated() {
        return obfuscated;
    }

    public TextStyleFormatting obfuscated(boolean obfuscated) {
        this.obfuscated = obfuscated;
        return this;
    }

    public TextStyleFormatting setObfuscated(boolean obfuscated) {
        this.obfuscated = obfuscated;
        return this;
    }

    public boolean isBorderEnabled() {
        return borderEnabled;
    }

    public TextStyleFormatting border(boolean enabled) {
        this.borderEnabled = enabled;
        return this;
    }

    public TextStyleFormatting setBorderEnabled(boolean enabled) {
        this.borderEnabled = enabled;
        return this;
    }

    public String getBorderColor() {
        return borderColorHex;
    }

    public TextStyleFormatting borderColor(String borderColorHex) {
        this.borderColorHex = borderColorHex;
        return this;
    }

    public TextStyleFormatting setBorderColor(String hex) {
        this.borderColorHex = hex;
        return this;
    }

    public String getClickAction() {
        return clickAction;
    }

    public String getClickValue() {
        return clickValue;
    }

    public TextStyleFormatting click(String action, String value) {
        this.clickAction = action;
        this.clickValue = value;
        return this;
    }

    public TextStyleFormatting setClickEvent(String action, String value) {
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

    public TextStyleFormatting hover(String action, String value) {
        this.hoverAction = action;
        this.hoverValue = value;
        return this;
    }

    public TextStyleFormatting setHoverEvent(String action, String value) {
        this.hoverAction = action;
        this.hoverValue = value;
        return this;
    }

    public int getOffsetX() {
        return offsetX;
    }

    public TextStyleFormatting setOffsetX(int offsetX) {
        this.offsetX = offsetX;
        return this;
    }

    public int getOffsetY() {
        return offsetY;
    }

    public TextStyleFormatting setOffsetY(int offsetY) {
        this.offsetY = offsetY;
        return this;
    }

    public TextStyleFormatting offset(int x, int y) {
        this.offsetX = x;
        this.offsetY = y;
        return this;
    }

    public TextStyleFormatting copy() {
        return new TextStyleFormatting(this.colorHex)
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
        if (!(o instanceof TextStyleFormatting)) return false;
        TextStyleFormatting sbStyle = (TextStyleFormatting) o;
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
