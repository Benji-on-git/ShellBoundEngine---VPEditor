package com.daddyzilla.sbengine.sbcore.services.sbcolor.translate;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Expands color macros like <error>, <warn>, <info> into full markup tags.
 */
public class SBColorMacroResolver {

    private static final Map<String, String> macroMap = new HashMap<>();

    static {
        macroMap.put("error", "gradient:R.3:R.5");
        macroMap.put("warn", "gradient:YW.2:OR.3");
        macroMap.put("info", "color:BLU.3");
        macroMap.put("success", "gradient:GRN.2:GRN.5");
        macroMap.put("highlight", "gradient:PK.2:PR.2");
        macroMap.put("dim", "color:SH.3");
        macroMap.put("neutral", "color:SH.2");
    }

    private static final Pattern macroPattern = Pattern.compile("<(\\w+)>");

    /**
     * Expands known macros inside a raw markup string.
     * @param input Raw text
     * @return Resolved string with macros replaced
     */
    public static String resolveMacros(String input) {
        if (input == null || input.isEmpty()) return "";

        Matcher matcher = macroPattern.matcher(input);
        StringBuffer sb = new StringBuffer();

        while (matcher.find()) {
            String key = matcher.group(1).toLowerCase();
            String replacement = macroMap.containsKey(key) ? "<" + macroMap.get(key) + ">" : matcher.group(0);
            matcher.appendReplacement(sb, Matcher.quoteReplacement(replacement));
        }

        matcher.appendTail(sb);
        return sb.toString();
    }

    /**
     * Adds or overrides a macro at runtime.
     * @param name Macro name (no angle brackets)
     * @param replacement Markup string (e.g. gradient:PR.1:PR.4)
     */
    public static void registerMacro(String name, String replacement) {
        macroMap.put(name.toLowerCase(), replacement);
    }

    /**
     * Removes a macro if it exists.
     * @param name Macro name to remove
     */
    public static void unregisterMacro(String name) {
        macroMap.remove(name.toLowerCase());
    }

    /**
     * Returns all registered macros.
     */
    public static Map<String, String> getMacros() {
        return new HashMap<>(macroMap);
    }
}
