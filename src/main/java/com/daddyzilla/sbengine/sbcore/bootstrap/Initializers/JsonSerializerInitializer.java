// File: sbcore/bootstrap/Initializers/JsonSerializerInitializer.java
package com.daddyzilla.sbengine.sbcore.bootstrap.Initializers;

import com.daddyzilla.sbengine.sbcore.accesspoint.SBAccess;
import com.daddyzilla.sbengine.sbcore.bridgelayer.AccessManager;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbtext.textstylers.TextElement;
import com.daddyzilla.sbengine.sbcore.services.sbtools.serializers.JsonSerializer;

public final class JsonSerializerInitializer {
    private JsonSerializerInitializer() {}

    public static void install(AccessManager am) {
        // Register the concrete serializer with the facade
        SBAccess.setJsonSerializer(new JsonSerializer());

        // Optional: expose convenience bus methods
        am.registerMethod("json.toObject", args -> {
            if (args == null || args.length < 1) {
                throw new IllegalArgumentException("json.toObject(SBComponent)");
            }
            return SBAccess.serializeSBComponent((TextElement) args[0]);
        });

        am.registerMethod("json.toString", args -> {
            if (args == null || args.length < 1) {
                throw new IllegalArgumentException("json.toString(SBComponent)");
            }
            return SBAccess.toJsonString((TextElement) args[0]);
        });

        // Friendly aliases
        am.alias("json.serialize",   "json.toObject");
        am.alias("json.stringify",   "json.toString");
        am.alias("mcjson.object",    "json.toObject");
        am.alias("mcjson.string",    "json.toString");
    }
}
