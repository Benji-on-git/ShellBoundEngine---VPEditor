package com.daddyzilla.sbengine.plugins.sbcolor.output;

import com.daddyzilla.sbengine.plugins.sbcolor.engine.SBComponent;
import com.daddyzilla.sbengine.plugins.sbcolor.engine.SBStyle;
import com.daddyzilla.sbengine.sbcore.accesspoint.SBAccess;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonObjectData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.*;

/**
 * Serializes SBComponents into Minecraft-compatible JSON format.
 */
public class SBJsonSerializer {

    /**
     * Converts an SBComponent to a Minecraft-style JSON object.
     *
     * @param component The component to convert
     * @return A SBJsonObjectData representing the component
     */
    public static SBJsonObjectData toJson(SBComponent component) {
        if (component == null) {
            return new SBJsonObjectLogic().getData();
        }

        // Create logic wrapper using AccessManager
        SBJsonObjectLogic json = (SBJsonObjectLogic) SBAccess.createJsonByName("object");

        json.addProperty("text", component.getText() != null ? component.getText() : "");

        SBStyle style = component.getStyle();
        if (style != null) {
            if (style.getColor() != null) json.addProperty("color", style.getColor());
            if (style.isBold()) json.addProperty("bold", true);
            if (style.isItalic()) json.addProperty("italic", true);
            if (style.isUnderlined()) json.addProperty("underlined", true);
            if (style.isStrikethrough()) json.addProperty("strikethrough", true);
            if (style.isObfuscated()) json.addProperty("obfuscated", true);

            if (style.getClickAction() != null && style.getClickValue() != null) {
                SBJsonObjectLogic clickEvent = new SBJsonObjectLogic();
                clickEvent.addProperty("action", style.getClickAction());
                clickEvent.addProperty("value", style.getClickValue());
                json.add("clickEvent", clickEvent);
            }

            if (style.getHoverAction() != null && style.getHoverValue() != null) {
                SBJsonObjectLogic hoverEvent = new SBJsonObjectLogic();
                hoverEvent.addProperty("action", style.getHoverAction());
                hoverEvent.addProperty("value", style.getHoverValue());
                json.add("hoverEvent", hoverEvent);
            }
        }

        if (component.getChildren() != null && !component.getChildren().isEmpty()) {
            SBJsonArrayLogic extra = new SBJsonArrayLogic();
            for (SBComponent child : component.getChildren()) {
                SBJsonObjectData childJson = toJson(child);
                extra.add(new SBJsonObjectLogic(childJson));
            }
            json.add("extra", extra);
        }

        return json.getData();
    }

    /**
     * Converts the component to a full JSON string.
     *
     * @param component SBComponent to convert
     * @return JSON string
     */
    public static String toString(SBComponent component) {
        SBJsonObjectLogic logic = new SBJsonObjectLogic(toJson(component));
        return logic.toJsonString();
    }
}
