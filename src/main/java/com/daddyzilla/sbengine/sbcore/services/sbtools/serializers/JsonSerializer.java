// File: sbcore/services/sbtools/serializers/JsonSerializer.java
package com.daddyzilla.sbengine.sbcore.services.sbtools.serializers;

import com.daddyzilla.sbengine.sbcore.accesspoint.SBAccess;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonObjectData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonArrayLogic;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonObjectLogic;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.textstylers.TextElement;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.textstylers.TextStyleFormatting;

/**
 * ============================================================
 *  SBEngine - JsonSerializer (TextElement → SBJson)
 * ------------------------------------------------------------
 *  Serializes a TextElement tree into SBJsonObjectData compatible
 *  with the engine's text format:
 *
 *   {
 *     "text": "...",
 *     "color": "...",
 *     "bold": true, "italic": true, "underlined": true,
 *     "strikethrough": true, "obfuscated": true,
 *     "clickEvent": { "action": "...", "value": "..." },
 *     "hoverEvent": { "action": "...", "value": "..." },
 *     "extra": [ { ...child... }, ... ]
 *   }
 *
 *  Responsibilities:
 *   • Extract style flags and events from TextStyleFormatting
 *   • Recurse children into "extra" array
 *   • Provide SBJsonObjectData and JSON string output
 *
 *  Notes:
 *   • Stateless; safe to reuse
 *   • Registered via SBAccess.setJsonSerializer(...)
 * ============================================================
 */
public final class JsonSerializer implements SBAccess.JsonSerializer {

    @Override
    public SBJsonObjectData serializeSBComponent(TextElement component) {
        if (component == null) {
            return new SBJsonObjectLogic().getData();
        }

        // You can keep using the factory or directly new the logic object.
        SBJsonObjectLogic json = asObject(SBAccess.createJsonByName("object"));
        json.addProperty("text", safe(component.getText()));

        // Style fields
        TextStyleFormatting style = component.getStyle();
        if (style != null) {
            addIfNotNull(json, "color", style.getColor());
            addIfTrue(json, "bold",          style.isBold());
            addIfTrue(json, "italic",        style.isItalic());
            addIfTrue(json, "underlined",    style.isUnderlined());
            addIfTrue(json, "strikethrough", style.isStrikethrough());
            addIfTrue(json, "obfuscated",    style.isObfuscated());

            if (style.getClickAction() != null && style.getClickValue() != null) {
                SBJsonObjectLogic clickEvent = new SBJsonObjectLogic();
                clickEvent.addProperty("action", style.getClickAction());
                clickEvent.addProperty("value",  style.getClickValue());
                json.add("clickEvent", clickEvent);
            }
            if (style.getHoverAction() != null && style.getHoverValue() != null) {
                SBJsonObjectLogic hoverEvent = new SBJsonObjectLogic();
                hoverEvent.addProperty("action", style.getHoverAction());
                hoverEvent.addProperty("value",  style.getHoverValue());
                json.add("hoverEvent", hoverEvent);
            }
        }

        // Children → "extra"
        if (component.getChildren() != null && !component.getChildren().isEmpty()) {
            SBJsonArrayLogic extra = new SBJsonArrayLogic();
            for (TextElement child : component.getChildren()) {
                extra.add(new SBJsonObjectLogic(serializeSBComponent(child)));
            }
            json.add("extra", extra);
        }

        return json.getData();
    }

    @Override
    public String toJsonString(TextElement component) {
        return new SBJsonObjectLogic(serializeSBComponent(component)).toJsonString();
    }

    // ---------------- helpers ----------------

    private static String safe(String s) { return s == null ? "" : s; }

    private static void addIfTrue(SBJsonObjectLogic obj, String key, boolean flag) {
        if (flag) obj.addProperty(key, true);
    }

    private static void addIfNotNull(SBJsonObjectLogic obj, String key, String val) {
        if (val != null) obj.addProperty(key, val);
    }

    private static SBJsonObjectLogic asObject(Object maybe) {
        // SBAccess.createJsonByName("object") should already return an object,
        // but this guards against changes in the factory.
        if (maybe instanceof SBJsonObjectLogic o) return o;
        return new SBJsonObjectLogic();
    }
}
