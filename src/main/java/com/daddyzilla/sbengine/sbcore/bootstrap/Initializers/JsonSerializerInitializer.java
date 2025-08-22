/**
 * ============================================================
 *  SBEngine – JsonSerializerInitializer
 * ============================================================
 *  Layer: Bootstrap / Initializers
 *
 *  Purpose
 *  -------
 *  Installs the in-house JSON serializer into the global access
 *  point ({@link SBAccess}) and exposes serialization methods on
 *  the {@link AccessManager} bus. This allows components (such as
 *  {@link TextElement}) to be converted into SBEngine’s JSON format
 *  without relying on external libraries.
 *
 *  What it does
 *  ------------
 *  Invoking {@code JsonSerializerInitializer.install(accessManager)} will:
 *    1) Register a {@link JsonSerializer} instance as the active
 *       serializer via {@link SBAccess#setJsonSerializer}.
 *    2) Register the following methods into {@link AccessManager}:
 *         • {@code "json.toObject"} → serialize a {@link TextElement}
 *           into an {@code SBJsonObjectData}.
 *         • {@code "json.toString"} → serialize a {@link TextElement}
 *           into its JSON string form.
 *    3) Install several friendly aliases that point to the same methods
 *       (e.g. {@code "json.serialize"}, {@code "json.stringify"},
 *       {@code "mcjson.object"}, {@code "mcjson.string"}).
 *
 *  When to call
 *  ------------
 *  Call once during engine boot, after {@link AccessManager} has been
 *  initialized but before JSON-based services or plugins are loaded:
 *
 *    AccessManager.initialize(...);
 *    JsonSerializerInitializer.install(accessManager);
 *
 *  Arguments
 *  ---------
 *  • {@code am}: an initialized {@link AccessManager} instance.
 *
 *  Thread-safety
 *  -------------
 *  Registration is performed once per provided {@link AccessManager}.
 *  This initializer is idempotent if not called multiple times with
 *  conflicting serializers.
 *
 *  Error handling
 *  --------------
 *  • Calling {@code json.toObject} or {@code json.toString} with fewer
 *    than 1 argument will throw {@link IllegalArgumentException}.
 *  • Passing a non-{@link TextElement} argument will result in a
 *    {@link ClassCastException}.
 *
 *  Rationale
 *  ---------
 *  Provides a clean bootstrap hook for JSON serialization without
 *  external dependencies, ensuring that core SBEngine components
 *  (e.g. text styling, config objects) can serialize into JSON for
 *  persistence, inspection, and interop.
 * ============================================================
 */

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
