/* -------------------------------------------------------------
 * TextTagResolver
 * -------------------------------------------------------------
 * Purpose:
 *   Tokenize lightweight markup tags in plain text so higher-level
 *   translators can apply styling/gradients/etc.
 *
 * Recognized forms:
 *   - <tag>                 (no args)
 *   - <tag:args>            (single arg blob, not parsed here)
 *   - </tag>                (closing tag discovery only)
 *
 * Notes:
 *   - No AWT/Swing dependencies.
 *   - This class does not validate tag semantics; it only extracts
 *     names and the raw args payload. Interpretation happens upstream
 *     (e.g., SBMarkupTranslator, SBGradientResolver).
 *   - Tags cannot be nested across raw tokenization in this utility;
 *     nesting is handled by the translator.
 *
 * Regex details:
 *   - TAG_PATTERN matches "<name>" or "<name:...>"
 *   - END_TAG_PATTERN matches "</name>"
 *   - Name is any run of non-whitespace characters that excludes '<' and '>'.
 *     Args are captured as everything after the first ':' until '>'.
 * ------------------------------------------------------------- */

package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.textconvertors;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class TextTagResolver {

    private TextTagResolver() {}

    private static final Pattern TAG_PATTERN      = Pattern.compile("<([^<>\\s]+?)(:[^<>]+)?>");
    private static final Pattern END_TAG_PATTERN  = Pattern.compile("</([^<>\\s]+?)>");

    /**
     * Extracts all tags in the format &lt;tag:arg&gt; or &lt;tag&gt; from a line of text.
     * Returns tokens in the order they appear.
     */
    public static List<TagToken> tokenize(String input) {
        List<TagToken> tokens = new ArrayList<>();
        if (input == null || input.isEmpty()) return tokens;

        Matcher matcher = TAG_PATTERN.matcher(input);
        while (matcher.find()) {
            String raw  = matcher.group(0);
            String name = matcher.group(1);
            String args = matcher.group(2);
            tokens.add(new TagToken(raw, name, args != null ? args.substring(1) : null));
        }
        return tokens;
    }

    /**
     * Finds the first closing tag &lt;/name&gt; in the input, if any.
     */
    public static Optional<String> findClosingTag(String input) {
        if (input == null || input.isEmpty()) return Optional.empty();
        Matcher matcher = END_TAG_PATTERN.matcher(input);
        return matcher.find() ? Optional.of(matcher.group(1)) : Optional.empty();
    }

    /** Represents a parsed tag token (name + optional raw args). */
    public static final class TagToken {
        private final String raw;
        private final String name;
        private final String args;

        public TagToken(String raw, String name, String args) {
            this.raw  = raw;
            this.name = name;
            this.args = args;
        }

        public String getRaw()  { return raw; }
        public String getName() { return name; }
        public String getArgs() { return args; }

        @Override
        public String toString() {
            return "<" + name + (args != null ? ":" + args : "") + ">";
        }
    }
}
