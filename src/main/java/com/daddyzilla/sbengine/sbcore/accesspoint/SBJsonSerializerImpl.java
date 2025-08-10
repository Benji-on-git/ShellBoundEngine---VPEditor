package com.daddyzilla.sbengine.sbcore.accesspoint;

import com.daddyzilla.sbengine.plugins.sbcolor.engine.SBComponent;
import com.daddyzilla.sbengine.plugins.sbcolor.engine.SBStyle;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.*;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.*;

/**
 * Serializes SBComponent into JSON using logic-layer wrappers only.
 */
public class SBJsonSerializerImpl implements JsonSerializerInterface {

    @Override
    public SBJsonObjectData serializeSBComponent(SBComponent component) {
        if (component == null) {
            return new SBJsonObjectLogic().getData();  // Return empty object
        }

        SBJsonObjectLogic json = new SBJsonObjectLogic();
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
            SBJsonArrayLogic extra = new SBJsonArrayLogic(new SBJsonArrayData());
            for (SBComponent child : component.getChildren()) {
                SBJsonObjectData childJson = serializeSBComponent(child);
                extra.add(new SBJsonObjectLogic(childJson));
            }
            json.add("extra", extra);
        }

        return json.getData();
    }

    @Override
    public String toJsonString(SBComponent component) {
        SBJsonObjectLogic logic = new SBJsonObjectLogic(serializeSBComponent(component));
        return logic.toJsonString();
    }
}
