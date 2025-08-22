/* -------------------------------------------------------------
 * ColorMacroResolver
 * -------------------------------------------------------------
 * Purpose:
 *   Expand short color macros (e.g., <error>, <warn>, <info>) into
 *   full markup tags that SBMarkupTranslator understands, such as
 *   <gradient:...> or <color:...>.
 *
 * Examples:
 *   Input:  "<error>Error!</error>"
 *   Pass 1: resolveMacros(...) → "<gradient:R.3:R.5>Error!</error>"
 *   Pass 2: SBMarkupTranslator.parse(...) applies styles
 *
 * Notes:
 *   - No AWT/Swing dependencies.
 *   - Macro expansion is syntactic sugar only; unknown macros are left
 *     untouched (e.g., <foo> → <foo>).
 *   - Registry is mutable at runtime via registerMacro/unregisterMacro.
 *   - Only expands the opening tag placeholder (e.g., <error>); closing
 *     tags like </error> are not modified.
 *
 * Threading:
 *   - Uses a plain HashMap; if macros are modified from multiple threads,
 *     wrap calls or swap to a concurrent map.
 * ------------------------------------------------------------- */

package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.textconvertors;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ColorMacroResolver {

    private ColorMacroResolver() {}

    private static final Map<String, String> macroMap = new HashMap<>();

    static {
        macroMap.put("error",     "gradient:R.3:R.5");
        macroMap.put("warn",      "gradient:YW.2:OR.3");
        macroMap.put("info",      "color:BLU.3");
        macroMap.put("success",   "gradient:GRN.2:GRN.5");
        macroMap.put("highlight", "gradient:PK.2:PR.2");
        macroMap.put("dim",       "color:SH.3");
        macroMap.put("neutral",   "color:SH.2");
    }

    // Matches <name> where name is [A-Za-z0-9_]+
    private static final Pattern macroPattern = Pattern.compile("<(\\w+)>");

    /**
     * Expands known macros inside a raw markup string.
     * Unknown macros are left as-is.
     *
     * @param input raw text containing macros like <error>
     * @return string with macros replaced by full opening tags, e.g.
     *         "<gradient:R.3:R.5>" (closing tags are not changed)
     */
    public static String resolveMacros(String input) {
        if (input == null || input.isEmpty()) return "";

        Matcher matcher = macroPattern.matcher(input);
        StringBuffer sb = new StringBuffer();

        while (matcher.find()) {
            String key = matcher.group(1).toLowerCase();
            String replacement = macroMap.containsKey(key)
                    ? "<" + macroMap.get(key) + ">"
                    : matcher.group(0); // leave unknowns alone
            matcher.appendReplacement(sb, Matcher.quoteReplacement(replacement));
        }

        matcher.appendTail(sb);
        return sb.toString();
    }

    /** Adds or overrides a macro at runtime. Name is case-insensitive. */
    public static void registerMacro(String name, String replacement) {
        if (name == null || name.isEmpty()) return;
        macroMap.put(name.toLowerCase(), replacement);
    }

    /** Removes a macro if it exists. Name is case-insensitive. */
    public static void unregisterMacro(String name) {
        if (name == null || name.isEmpty()) return;
        macroMap.remove(name.toLowerCase());
    }

    /** Returns a defensive copy of all registered macros. */
    public static Map<String, String> getMacros() {
        return new HashMap<>(macroMap);
    }
}
