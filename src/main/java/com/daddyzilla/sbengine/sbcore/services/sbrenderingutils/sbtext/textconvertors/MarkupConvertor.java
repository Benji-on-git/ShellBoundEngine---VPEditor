/* -------------------------------------------------------------
 * MarkupConvertor
 * -------------------------------------------------------------
 * Purpose:
 *   Convert lightweight markup into styled text elements for SBEngine.
 *   Examples:
 *     <color:#ff0000><bold>Hello</bold></color>
 *     <gradient:#ff0000:#0000ff>Text</gradient>
 *
 * Output:
 *   A List<TextElement> where each element contains text + TextStyleFormatting.
 *   Gradient sections expand into per-character elements with interpolated colors.
 *
 * Supported tags (case-insensitive):
 *   <color:HEX> ... </color>         // HEX can be #rgb, #rrggbb, #aarrggbb or palette key (resolved downstream)
 *   <bold> ... </bold>
 *   <italic> ... </italic>
 *   <underlined> ... </underlined>
 *   <gradient:START:END> ... </gradient>   // simple two-stop gradient
 *
 * Notes:
 *   - No AWT/Swing dependencies; uses engine-native text stylers.
 *   - Style tags are stacked (nested) via a simple push/pop stack.
 *   - Unknown tags are ignored; text is preserved.
 *   - Closing tags pop safely (won’t underflow the stack).
 *
 * Integration:
 *   - Uses TextStyleBuilder to accumulate styled segments.
 *   - Delegates gradient generation to SBGradientGenerator (which returns TextElement runs).
 * ------------------------------------------------------------- */

package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.textconvertors;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import com.daddyzilla.sbengine.sbcore.services.sbcolor.colors.SBGradientGenerator;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.textstylers.TextElement;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.textstylers.TextStyleBuilder;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.textstylers.TextStyleFormatting;

public final class MarkupConvertor {

    private MarkupConvertor() {}

    /** Parse a markup string into styled text elements. */
    public static List<TextElement> parse(String input) {
        List<TextElement> output = new ArrayList<>();
        if (input == null || input.isEmpty()) return output;

        Deque<TextStyleFormatting> styleStack = new ArrayDeque<>();
        styleStack.push(new TextStyleFormatting()); // base style

        TextStyleBuilder builder = new TextStyleBuilder();
        StringBuilder buffer = new StringBuilder();
        StringBuilder tagBuffer = new StringBuilder();
        boolean inTag = false;

        String activeGradientStart = null;
        String activeGradientEnd   = null;
        boolean gradientActive     = false;

        for (int i = 0; i < input.length(); i++) {
            char ch = input.charAt(i);

            if (ch == '<') {
                inTag = true;

                // Flush plain text collected so far
                if (buffer.length() > 0) {
                    if (gradientActive && activeGradientStart != null && activeGradientEnd != null) {
                        List<TextElement> gradient = SBGradientGenerator.generate(
                            buffer.toString(),
                            activeGradientStart,
                            activeGradientEnd,
                            styleStack.peek().copy()
                        );
                        builder.append(gradient);
                    } else {
                        builder.append(buffer.toString());
                    }
                    buffer.setLength(0);
                }

                tagBuffer.setLength(0);
                tagBuffer.append(ch);
                continue;
            }

            if (ch == '>' && inTag) {
                tagBuffer.append(ch);
                inTag = false;

                String rawTag = tagBuffer.toString().replaceAll("[<>]", "").trim();
                String lower  = rawTag.toLowerCase();

                if (lower.startsWith("color:")) {
                    // <color:...>
                    String color = rawTag.substring(6).trim();
                    TextStyleFormatting newStyle = styleStack.peek().copy().setColor(color);
                    styleStack.push(newStyle);
                    builder.color(color);

                } else if (lower.equals("/color")) {
                    // </color>
                    if (styleStack.size() > 1) styleStack.pop();
                    builder.color(styleStack.peek().getColor());

                } else if (lower.equals("bold")) {
                    TextStyleFormatting newStyle = styleStack.peek().copy().setBold(true);
                    styleStack.push(newStyle);
                    builder.bold(true);

                } else if (lower.equals("/bold")) {
                    if (styleStack.size() > 1) styleStack.pop();
                    builder.bold(styleStack.peek().isBold());

                } else if (lower.equals("italic")) {
                    TextStyleFormatting newStyle = styleStack.peek().copy().setItalic(true);
                    styleStack.push(newStyle);
                    builder.italic(true);

                } else if (lower.equals("/italic")) {
                    if (styleStack.size() > 1) styleStack.pop();
                    builder.italic(styleStack.peek().isItalic());

                } else if (lower.equals("underlined")) {
                    TextStyleFormatting newStyle = styleStack.peek().copy().setUnderlined(true);
                    styleStack.push(newStyle);
                    builder.underlined(true);

                } else if (lower.equals("/underlined")) {
                    if (styleStack.size() > 1) styleStack.pop();
                    builder.underlined(styleStack.peek().isUnderlined());

                } else if (lower.startsWith("gradient:")) {
                    // <gradient:start:end>
                    String[] parts = rawTag.substring(9).split(":");
                    if (parts.length == 2) {
                        activeGradientStart = parts[0].trim();
                        activeGradientEnd   = parts[1].trim();
                        gradientActive = true;
                    }

                } else if (lower.equals("/gradient")) {
                    gradientActive = false;
                    activeGradientStart = null;
                    activeGradientEnd   = null;
                }

                continue;
            }

            if (inTag) {
                tagBuffer.append(ch);
            } else {
                buffer.append(ch);
            }
        }

        // Flush any remaining text
        if (buffer.length() > 0) {
            if (gradientActive && activeGradientStart != null && activeGradientEnd != null) {
                List<TextElement> gradient = SBGradientGenerator.generate(
                    buffer.toString(),
                    activeGradientStart,
                    activeGradientEnd,
                    styleStack.peek().copy()
                );
                builder.append(gradient);
            } else {
                builder.append(buffer.toString());
            }
        }

        // Always emit a root element (may be empty if nothing parsed)
        output.add(builder.build());
        return output;
    }
}
