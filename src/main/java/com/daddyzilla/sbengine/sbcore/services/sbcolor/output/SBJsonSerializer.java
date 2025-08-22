// File: sbcore/services/sbcolor/output/SBJsonSerializer.java
package com.daddyzilla.sbengine.sbcore.services.sbcolor.output;

import com.daddyzilla.sbengine.sbcore.accesspoint.SBAccess;
import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonObjectData;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.*;
import com.daddyzilla.sbengine.sbcore.services.sbcolor.engine.SBComponent;
import com.daddyzilla.sbengine.sbcore.services.sbcolor.engine.SBStyle;

public final class SBJsonSerializer implements SBAccess.JsonSerializer {

    @Override
    public SBJsonObjectData serializeSBComponent(SBComponent component) {
        if (component == null) return new SBJsonObjectLogic().getData();

        // You can keep this factory call, or just `new SBJsonObjectLogic()`
        SBJsonObjectLogic json = (SBJsonObjectLogic) SBAccess.createJsonByName("object");
        json.addProperty("text", component.getText() != null ? component.getText() : "");

        SBStyle style = component.getStyle();
        if (style != null) {
            if (style.getColor() != null) json.addProperty("color", style.getColor());
            if (style.isBold())          json.addProperty("bold", true);
            if (style.isItalic())        json.addProperty("italic", true);
            if (style.isUnderlined())    json.addProperty("underlined", true);
            if (style.isStrikethrough()) json.addProperty("strikethrough", true);
            if (style.isObfuscated())    json.addProperty("obfuscated", true);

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

        if (component.getChildren() != null && !component.getChildren().isEmpty()) {
            SBJsonArrayLogic extra = new SBJsonArrayLogic();
            for (SBComponent child : component.getChildren()) {
                extra.add(new SBJsonObjectLogic(serializeSBComponent(child)));
            }
            json.add("extra", extra);
        }

        return json.getData();
    }

    @Override
    public String toJsonString(SBComponent component) {
        return new SBJsonObjectLogic(serializeSBComponent(component)).toJsonString();
    }
}
