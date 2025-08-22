package com.daddyzilla.sbengine.sbcore.services.sbcolor.translate;

import java.util.*;

import com.daddyzilla.sbengine.sbcore.services.sbcolor.colors.SBGradientGenerator;
import com.daddyzilla.sbengine.sbcore.services.sbcolor.engine.SBBuilder;
import com.daddyzilla.sbengine.sbcore.services.sbcolor.engine.SBComponent;
import com.daddyzilla.sbengine.sbcore.services.sbcolor.engine.SBStyle;

/**
 * Converts markup tags like <color:#ff0000><bold>Hello</bold> or <gradient:RED.1:BLU.3>Text</gradient> into SBComponents.
 */
public class SBMarkupTranslator {

    public static List<SBComponent> parse(String input) {
        List<SBComponent> output = new ArrayList<>();
        if (input == null || input.isEmpty()) return output;

        Deque<SBStyle> styleStack = new ArrayDeque<>();
        styleStack.push(new SBStyle());

        SBBuilder builder = new SBBuilder();
        StringBuilder buffer = new StringBuilder();
        StringBuilder tagBuffer = new StringBuilder();
        boolean inTag = false;

        String activeGradientStart = null;
        String activeGradientEnd = null;
        boolean gradientActive = false;

        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);

            if (c == '<') {
                inTag = true;
                if (buffer.length() > 0) {
                    if (gradientActive && activeGradientStart != null && activeGradientEnd != null) {
                        List<SBComponent> gradient = SBGradientGenerator.generate(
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
                tagBuffer.append(c);
            } else if (c == '>' && inTag) {
                tagBuffer.append(c);
                inTag = false;

                String tag = tagBuffer.toString().replaceAll("[<>]", "").trim();
                String lowerTag = tag.toLowerCase();

                if (lowerTag.startsWith("color:")) {
                    String color = tag.substring(6).trim();
                    SBStyle newStyle = styleStack.peek().copy().setColor(color);
                    styleStack.push(newStyle);
                    builder.color(color);
                } else if (lowerTag.equals("bold")) {
                    SBStyle newStyle = styleStack.peek().copy().setBold(true);
                    styleStack.push(newStyle);
                    builder.bold(true);
                } else if (lowerTag.equals("/bold")) {
                    styleStack.pop();
                    builder.bold(styleStack.peek().isBold());
                } else if (lowerTag.equals("italic")) {
                    SBStyle newStyle = styleStack.peek().copy().setItalic(true);
                    styleStack.push(newStyle);
                    builder.italic(true);
                } else if (lowerTag.equals("/italic")) {
                    styleStack.pop();
                    builder.italic(styleStack.peek().isItalic());
                } else if (lowerTag.equals("underlined")) {
                    SBStyle newStyle = styleStack.peek().copy().setUnderlined(true);
                    styleStack.push(newStyle);
                    builder.underlined(true);
                } else if (lowerTag.equals("/underlined")) {
                    styleStack.pop();
                    builder.underlined(styleStack.peek().isUnderlined());
                } else if (lowerTag.startsWith("gradient:")) {
                    String[] parts = tag.substring(9).split(":");
                    if (parts.length == 2) {
                        activeGradientStart = parts[0].trim();
                        activeGradientEnd = parts[1].trim();
                        gradientActive = true;
                    }
                } else if (lowerTag.equals("/gradient")) {
                    gradientActive = false;
                    activeGradientStart = null;
                    activeGradientEnd = null;
                }
            } else if (inTag) {
                tagBuffer.append(c);
            } else {
                buffer.append(c);
            }
        }

        // Flush remaining buffer
        if (buffer.length() > 0) {
            if (gradientActive && activeGradientStart != null && activeGradientEnd != null) {
                List<SBComponent> gradient = SBGradientGenerator.generate(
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

        output.add(builder.build()); // ✅ fixed line
        return output;
    }
}
