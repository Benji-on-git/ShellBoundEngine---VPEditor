package com.daddyzilla.sbengine.sbcore.services.sbcolor.translate;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses text for SBColor tags like <gradient:BLU.1:PR.3>Hello</gradient> or <color:#ff0000>
 */
public class SBTagResolver {
    private static final Pattern TAG_PATTERN = Pattern.compile("<([^<>\\s]+?)(:[^<>]+)?>");
    private static final Pattern END_TAG_PATTERN = Pattern.compile("</([^<>\\s]+?)>");

    /**
     * Extracts all tags in the format <tag:arg> or <tag> from a line of text.
     */
    public static List<TagToken> tokenize(String input) {
        List<TagToken> tokens = new ArrayList<>();
        if (input == null || input.isEmpty()) return tokens;

        Matcher matcher = TAG_PATTERN.matcher(input);
        while (matcher.find()) {
            String raw = matcher.group(0);
            String name = matcher.group(1);
            String args = matcher.group(2);
            tokens.add(new TagToken(raw, name, args != null ? args.substring(1) : null));
        }
        return tokens;
    }

    /**
     * Finds the closing tag name if present.
     */
    public static Optional<String> findClosingTag(String input) {
        Matcher matcher = END_TAG_PATTERN.matcher(input);
        return matcher.find() ? Optional.of(matcher.group(1)) : Optional.empty();
    }

    /**
     * Represents a parsed SBColor tag.
     */
    public static class TagToken {
        private final String raw;
        private final String name;
        private final String args;

        public TagToken(String raw, String name, String args) {
            this.raw = raw;
            this.name = name;
            this.args = args;
        }

        public String getRaw() {
            return raw;
        }

        public String getName() {
            return name;
        }

        public String getArgs() {
            return args;
        }

        @Override
        public String toString() {
            return "<" + name + (args != null ? ":" + args : "") + ">";
        }
    }
}
