package com.daddyzilla.sbengine.sbcore.productionlayer.pldr;

import com.daddyzilla.sbengine.sbcore.bridgelayer.AccessManager;
import com.daddyzilla.sbengine.sbcore.bridgelayer.SBMethodResolver;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonElementLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.NBTTagInterface;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.SBTypeInterface;

import java.util.Map;
import java.util.Optional;

/**
 * Resolves external raw values into SBEngine-internal types using universal registries.
 * Handles SBType, SBJsonElementLogic, and NBTTagInterface dynamic creation and method invocation.
 */
public class SBObjectResolver {

    private static final SBObjectResolver INSTANCE = new SBObjectResolver();

    public static SBObjectResolver getInstance() {
        return INSTANCE;
    }

    private SBObjectResolver() {
        // Private constructor for singleton
    }

    /**
     * Attempts to resolve an object to an SBType using the universal SBType registry.
     */
    public Optional<SBTypeInterface<?>> resolveToSBType(Object input) {
        if (input == null) return Optional.empty();

        if (input instanceof SBTypeInterface<?> type) {
            return Optional.of(type);
        }

        // Use AccessManager's SBTypeFacadeManager for lookup
        String typeName = input.getClass().getSimpleName();
        try {
            return Optional.ofNullable(AccessManager.getInstance().getSbTypeFacadeManager().createByName(typeName));
        } catch (Exception e) {
            // Not found or cannot create by name
        }

        return Optional.empty();
    }

    /**
     * Attempts to resolve an object to SBJsonElementLogic using the universal JSON registry.
     */
    public Optional<SBJsonElementLogic> resolveToJson(Object input) {
        if (input instanceof SBJsonElementLogic logic) {
            return Optional.of(logic);
        }

        try {
            if (input instanceof String str) {
                return Optional.ofNullable(AccessManager.getInstance().createJsonByName("primitive", str));
            }
            if (input instanceof Number num) {
                return Optional.ofNullable(AccessManager.getInstance().createJsonByName("primitive", num.toString()));
            }
            if (input instanceof Boolean bool) {
                return Optional.ofNullable(AccessManager.getInstance().createJsonByName("primitive", bool.toString()));
            }
        } catch (Exception e) {
            // Handle or log
        }

        return Optional.empty();
    }

    /**
     * Attempts to resolve an object to an NBTTagInterface using the universal NBT registry.
     */
    public Optional<NBTTagInterface> resolveToNBT(Object input) {
        if (input instanceof NBTTagInterface tag) {
            return Optional.of(tag);
        }

        try {
            if (input instanceof Byte b) {
                return Optional.ofNullable(AccessManager.getInstance().createNBTByName("byte", b));
            }
            if (input instanceof Integer i) {
                return Optional.ofNullable(AccessManager.getInstance().createNBTByName("int", i));
            }
            if (input instanceof String s) {
                return Optional.ofNullable(AccessManager.getInstance().createNBTByName("string", s));
            }
        } catch (Exception e) {
            // Handle or log
        }

        return Optional.empty();
    }

    /**
     * Resolves any supported internal SBEngine type dynamically.
     */
    public Object resolveDynamic(Object input) {
        if (input == null) return null;

        return resolveToSBType(input)
                .map(t -> (Object) t.parse(input, Map.of()))
                .or(() -> resolveToJson(input).map(j -> (Object) j))
                .or(() -> resolveToNBT(input).map(n -> (Object) n))
                .orElse(input);
    }

    /**
     * Attempts to invoke a method on a target if it implements SBMethodResolver.
     */
    public Optional<Object> invokeIfResolvable(Object target, String methodName, Map<String, Object> args) {
        if (target instanceof SBMethodResolver resolver) {
            try {
                return Optional.ofNullable(resolver.invoke(methodName, args));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return Optional.empty();
    }
}
