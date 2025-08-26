/**
 * ==============================================================
 *
 *                          SBAccess
 *
 * ==============================================================
 * ROLE
 *   Central static facade for all SBCore subsystems.
 *   Plugins and external modules should only depend on this class
 *   for interacting with the engine.
 *
 * WHAT IT IS / IS NOT
 *   - ✅ A stateless static facade (single point of entry).
 *   - ✅ Delegates to AccessManager and its registries.
 *   - ✅ Provides convenience aliases for factories, services,
 *     facades, caches, and dynamic bus calls.
 *   - ❌ Not a container: it does not *store* implementations
 *     beyond temporary serializer references.
 *   - ❌ Not for direct subsystem logic—always delegates.
 *
 * KEY RESPONSIBILITIES
 *   - JSON serialization bridge (TextElement → JSON).
 *   - Wrap AccessManager dynamic bus (`use`, `call`, `invoke`).
 *   - Provide factory/service registry aliases (`create`, `make`).
 *   - Expose typed facades (`as`, `helpers`, `util`).
 *   - Centralized access to NBT, JSON, SBType, Config, and caches.
 *   - Manage extension adapters (e.g., Camera2D, Surface).
 *
 * LIFECYCLE / INIT
 *   - Must be provided with an AccessManager via `setAccessManager(...)`
 *     or fallback to singleton `AccessManager.getInstance()`.
 *   - Optional: setJsonSerializer(...) before using serialization helpers.
 *   - After bootstrap initializers run, all factories/caches/facades
 *     become available through SBAccess.
 */

package com.daddyzilla.sbengine.sbcore.accesspoint;

import com.daddyzilla.sbengine.sbcore.componentlayer.sbdata.sbjsondata.SBJsonObjectData;
import com.daddyzilla.sbengine.sbcore.productionlayer.facade.facademanager.*;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factorycache.factorycachelogic.*;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryclass.*;
import com.daddyzilla.sbengine.sbcore.servicelayer.ServiceFactory;
import com.daddyzilla.sbengine.sbcore.services.rendering.sbcompositor.backend.SBCanvasSurface;
import com.daddyzilla.sbengine.sbcore.services.rendering.sbtext.fontmanagers.FontWrapper;
import com.daddyzilla.sbengine.sbcore.services.rendering.sbtext.fontsetlist.BitmapSet;
import com.daddyzilla.sbengine.sbcore.services.rendering.sbtext.fontsetlist.VectorSet;
import com.daddyzilla.sbengine.sbcore.services.rendering.sbtext.fontutils.TextMetrics;
import com.daddyzilla.sbengine.sbcore.services.rendering.sbtext.textstylers.TextElement;
import com.daddyzilla.sbengine.sbcore.bridgelayer.AccessManager;
import com.daddyzilla.sbengine.sbcore.componentlayer.sblogic.sbjsonlogic.SBJsonElementLogic;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.NBTTagInterface;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.SBTypeInterface;
import com.daddyzilla.sbengine.sbcore.productionlayer.factory.factoryinterface.PersistentInterface;

import java.util.Collection;
import java.util.Set;
import java.util.function.Function;

// NEW: rendering bridge imports
import com.daddyzilla.sbengine.sbcore.services.rendering.core.DrawList;
import com.daddyzilla.sbengine.sbcore.services.rendering.core.RawImage;
import com.daddyzilla.sbengine.sbcore.services.rendering.gpurendering.bridge.Renderer2D;
import com.daddyzilla.sbengine.sbcore.services.rendering.gpurendering.bridge.GpuViewportRenderer;
import com.daddyzilla.sbengine.sbcore.services.rendering.gpurendering.bridge.SoftwareRenderer2D;
import com.daddyzilla.sbengine.sbcore.services.rendering.gpurendering.gpurenderers.GPUBackend;
import com.daddyzilla.sbengine.sbcore.services.rendering.gpurendering.gpurenderers.GPUFactory;
import com.daddyzilla.sbengine.sbcore.services.rendering.gpurendering.platform.windows.SBGPUBackendWindows;
import com.daddyzilla.sbengine.sbcore.services.sbinput.inputmanagers.InputManager;

public final class SBAccess {

    private SBAccess() { }

    // =====================================================================
    // JSON Serialization (pluggable via AccessManager service registry)
    // =====================================================================

    public interface JsonSerializer {
        SBJsonObjectData serializeSBComponent(TextElement component);
        String toJsonString(TextElement component);
    }

    /** Register (or replace) the JSON serializer as an AccessManager service. */
    public static void setJsonSerializer(JsonSerializer serializer) {
        if (serializer == null) {
            throw new IllegalArgumentException("JsonSerializer must not be null");
        }
        getAccessManager().registerService("json", "serializer", serializer);
    }

    /** Fetch the JSON serializer from AccessManager's service registry. */
    public static JsonSerializer getJsonSerializer() {
        return getAccessManager().getService(JsonSerializer.class, "json", "serializer");
    }

    /** Convenience: TextElement -> SBJsonObjectData using the registered serializer. */
    public static SBJsonObjectData serializeSBComponent(TextElement component) {
        JsonSerializer ser = getJsonSerializer();
        return ser.serializeSBComponent(component);
    }

    /** Convenience: TextElement -> JSON string using the registered serializer. */
    public static String toJsonString(TextElement component) {
        JsonSerializer ser = getJsonSerializer();
        return ser.toJsonString(component);
    }

    // =====================================================================
    // AccessManager integration
    // =====================================================================

    private static AccessManager accessManager;

    public static void setAccessManager(AccessManager manager) {
        accessManager = manager;
    }

    public static AccessManager getAccessManager() {
        if (accessManager != null) return accessManager;
        try {
            return AccessManager.getInstance();
        } catch (IllegalStateException ignored) {
            throw new IllegalStateException("AccessManager not initialized");
        }
    }

    // =====================================================================
    // Dynamic bus (unified aliases)
    // =====================================================================

    /** Canonical dynamic-bus call. */
    public static Object use(String methodName, Object... args) {
        return getAccessManager().use(methodName, args);
    }

    /** Typed dynamic-bus call. */
    public static <T> T use(Class<T> returnType, String methodName, Object... args) {
        Object r = use(methodName, args);
        return returnType.isInstance(r) ? returnType.cast(r) : null;
    }

    // Synonyms (same semantics as use)
    public static Object call  (String methodName, Object... args) { return use(methodName, args); }
    public static Object method(String methodName, Object... args) { return use(methodName, args); }
    public static Object invoke(String methodName, Object... args) { return use(methodName, args); }
    public static Object read  (String methodName, Object... args) { return use(methodName, args); }
    public static Object write (String methodName, Object... args) { return use(methodName, args); }

    /** Register a canonical handler on the dynamic bus. */
    public static void registerMethod(String canonicalName, Function<Object[], Object> impl) {
        getAccessManager().registerMethod(canonicalName, impl);
    }

    /** Add an alias that resolves to a canonical name on the dynamic bus. */
    public static void alias(String alias, String canonicalName) {
        getAccessManager().alias(alias, canonicalName);
    }

    // =====================================================================
    // Generic FACTORY / SERVICE registry (unified aliases)
    // =====================================================================

    /** Untyped factory create. */
    public static Object create(String domain, String name, Object... args) {
        return getAccessManager().create(domain, name, args);
    }

    /** Typed factory create. */
    public static <T> T create(Class<T> type, String domain, String name, Object... args) {
        return getAccessManager().create(type, domain, name, args);
    }

    // Factory synonyms
    public static Object make  (String domain, String name, Object... args) { return create(domain, name, args); }
    public static Object build (String domain, String name, Object... args) { return create(domain, name, args); }
    public static Object job   (String domain, String name, Object... args) { return create(domain, name, args); }
    public static Object factor(String domain, String name, Object... args) { return create(domain, name, args); }

    public static <T> void registerFactory(String domain, String name, ServiceFactory<T> factory) {
        getAccessManager().registerFactory(domain, name, factory);
    }
    public static void unregisterFactory(String domain, String name) {
        getAccessManager().unregisterFactory(domain, name);
    }
    public static boolean hasFactory(String domain, String name) {
        return getAccessManager().hasFactory(domain, name);
    }

    // --- Services ---
    public static void registerService(String domain, String name, Object service) {
        getAccessManager().registerService(domain, name, service);
    }
    public static Object getService(String domain, String name) {
        return getAccessManager().getService(domain, name);
    }
    public static <T> T getService(Class<T> type, String domain, String name) {
        return getAccessManager().getService(type, domain, name);
    }

    // =====================================================================
    // === Typed facades (SBAccess.as(...) and synonyms) ====================
    // =====================================================================

    /** Get a typed facade previously registered in AccessManager. */
    public static <T> T as(Class<T> type) {
        return getAccessManager().getFacade(type);
    }

    /** Register/override a typed facade (usually done at bootstrap). */
    public static <T> void setFacade(Class<T> type, T impl) {
        getAccessManager().registerFacade(type, impl);
    }

    /** Synonym for as(...), if you like this style. */
    public static <T> T helpers(Class<T> type) { return as(type); }

    /** Default "core" helper (no-arg). Requires you to have registered this interface. */
    public static com.daddyzilla.sbengine.sbcore.servicelayer.helpers.CoreHelper helpers() {
        return as(com.daddyzilla.sbengine.sbcore.servicelayer.helpers.CoreHelper.class);
    }

    // You can keep your other no-arg synonyms mapping to the default CoreHelper:
    public static com.daddyzilla.sbengine.sbcore.servicelayer.helpers.CoreHelper util()  { return helpers(); }
    public static com.daddyzilla.sbengine.sbcore.servicelayer.helpers.CoreHelper helper(){ return helpers(); }
    public static com.daddyzilla.sbengine.sbcore.servicelayer.helpers.CoreHelper help()  { return helpers(); }
    public static com.daddyzilla.sbengine.sbcore.servicelayer.helpers.CoreHelper make()  { return helpers(); }
    public static com.daddyzilla.sbengine.sbcore.servicelayer.helpers.CoreHelper fix()   { return helpers(); }

    // =====================================================================
    // NBT / JSON / SBType / Config / Caches convenience
    // =====================================================================

    // NBT
    public static NBTFacadeManager<NBTTagInterface> getNbtFacadeManager() {
        return getAccessManager().getNbtFacadeManager();
    }
    public static NBTTagInterface createNBTByName(String name, Object... args) {
        return getAccessManager().createNBTByName(name, args);
    }
    public static NBTTagInterface createNBTById(byte id, Object... args) {
        return getAccessManager().createNBTById(id, args);
    }

    // JSON
    public static SBJsonFacadeManager<SBJsonElementLogic> getSbJsonFacadeManager() {
        return getAccessManager().getJsonManager();
    }
    public static SBJsonElementLogic createJsonByName(String name, Object... args) {
        return getAccessManager().createJsonByName(name, args);
    }
    public static SBJsonElementLogic createJsonById(byte id, Object... args) {
        return getAccessManager().createJsonById(id, args);
    }

    // SBType
    public static SBTypeFacadeManager<SBTypeInterface<?>> getSbTypeFacadeManager() {
        return getAccessManager().getSbTypeFacadeManager();
    }
    public static SBTypeInterface<?> createSBTypeByName(String name, Object... args) {
        return getAccessManager().getTypeLogic().createByName(name, args);
    }

    // Factories (convenience)
    public static NBTFactory getNbtFactory() { return getAccessManager().getNbtFactory(); }
    public static SBJsonFactory getSbJsonFactory() { return getAccessManager().getSbJsonFactory(); }
    public static SBTypeFactory getSbTypeFactory() { return getAccessManager().getSbTypeFactory(); }

    // Caches
    public static NBTCacheLogic getNbtCache()   { return getAccessManager().getNbtCache(); }
    public static SBJsonCacheLogic getJsonCache(){ return getAccessManager().getJsonCache(); }
    public static SBTypeCacheLogic getTypeCache(){ return getAccessManager().getTypeCache(); }
    public static SBConfigCacheLogic getConfigCache() { return getAccessManager().getConfigCache(); }

    // Config
    public static SBConfigManager getConfigManager() { return getAccessManager().getConfigManager(); }

    // Central Cache Registry
    public static void registerCache(String name, PersistentInterface<?> cache) {
        getAccessManager().registerCache(name, cache);
    }
    public static PersistentInterface<?> getCache(String name) {
        return getAccessManager().getCache(name);
    }
    public static Set<String> getAllCacheNames() {
        return getAccessManager().getAllCacheNames();
    }
    public static Collection<PersistentInterface<?>> getAllCaches() {
        return getAccessManager().getAllCaches();
    }

    // =====================================================================
    // Extensions: enums, aliases, and adapters available via SBAccess
    // =====================================================================

    /** Extension hub available via SBAccess only. */
    public static final class Ext {

        /** All supported extension kinds. */
        public enum Kind {
            CAMERA2D,
            SURFACE
        }

        /** Alias for the core camera contract. */
        public interface CoreCameraContract { }

        /** Alias for the core surface contract. */
        public interface Surface extends SBCanvasSurface { }

        /** Generic adapter: convert an arbitrary object into a requested extension type (or null). */
        @FunctionalInterface
        public interface Adapter<T> { T adapt(Object source); }

        private static final java.util.EnumMap<Kind, Adapter<?>> ADAPTERS =
                new java.util.EnumMap<>(Kind.class);

        public static <T> void register(Kind kind, Adapter<T> adapter) {
            if (kind == null || adapter == null) {
                throw new IllegalArgumentException("kind/adapter must not be null");
            }
            ADAPTERS.put(kind, adapter);
        }

        @SuppressWarnings("unchecked")
        public static <T> T adapt(Kind kind, Object source, T defaultValue) {
            if (source == null) return defaultValue;

            switch (kind) {
                case CAMERA2D -> {
                    if (source instanceof CoreCameraContract)
                        return (T) source;
                }
                case SURFACE -> {
                    if (source instanceof Surface) return (T) source;
                    if (source instanceof SBCanvasSurface)
                        return (T) source;
                }
            }

            Adapter<?> adapter = ADAPTERS.get(kind);
            if (adapter != null) {
                Object r = ((Adapter<Object>) adapter).adapt(source);
                if (r != null) return (T) r;
            }
            return defaultValue;
        }

        private Ext() { }
    }

    // =====================================================================
    // Text subsystem facade (fonts, measurement, stylers, converters)
    // =====================================================================

    /**
     * Minimal typed facade for the text subsystem.
     * Provide a real implementation at bootstrap via:
     *   SBAccess.setFacade(SBAccess.TextFacade.class, new DefaultTextFacade());
     */
    public interface TextFacade {
        // Fonts
        FontWrapper registerFontBitmap(String key, BitmapSet set, int spacingPx);
        FontWrapper registerFontVector(String key, VectorSet set);
        FontWrapper getFont(String key);
        FontWrapper getFontOrDefault(String key);
        FontWrapper defaultFont();
        FontWrapper fallbackFont();
        void setDefaultFontKey(String key);
        void setFallbackFontKey(String key);

        // Measurement
        TextMetrics measureText(String text, String fontKey, int pxSize);

        // Stylers / Converters
        void registerTextStyler(String key, TextStyler styler);
        TextStyler getTextStyler(String key);
        void registerTextConverter(String key, TextConverter converter);
        TextConverter getTextConverter(String key);
    }

    /** Placeholder for a text styler (you can replace with your own interface). */
    public interface TextStyler { /* add methods later as needed */ }

    /** Placeholder for a text converter (e.g., markup → TextElements). */
    public interface TextConverter { /* add methods later as needed */ }

    /** Get the text facade (must be registered during bootstrap). */
    public static TextFacade text() {
        return as(TextFacade.class);
    }

    // ---- Static convenience routing to TextFacade ----

    // Fonts
    public static FontWrapper registerFontBitmap(String key, BitmapSet set, int spacingPx) {
        return text().registerFontBitmap(key, set, spacingPx);
    }
    public static FontWrapper registerFontVector(String key, VectorSet set) {
        return text().registerFontVector(key, set);
    }
    public static FontWrapper getFont(String key)            { return text().getFont(key); }
    public static FontWrapper getFontOrDefault(String key)   { return text().getFontOrDefault(key); }
    public static FontWrapper defaultFont()                  { return text().defaultFont(); }
    public static FontWrapper fallbackFont()                 { return text().fallbackFont(); }
    public static void setDefaultFontKey(String key)         { text().setDefaultFontKey(key); }
    public static void setFallbackFontKey(String key)        { text().setFallbackFontKey(key); }

    // Measurement
    public static TextMetrics measureText(String text, String fontKey, int pxSize) {
        return text().measureText(text, fontKey, pxSize);
    }

    // Stylers
    public static void registerTextStyler(String key, TextStyler styler) {
        text().registerTextStyler(key, styler);
    }
    public static TextStyler getTextStyler(String key) {
        return text().getTextStyler(key);
    }

    // Converters
    public static void registerTextConverter(String key, TextConverter converter) {
        text().registerTextConverter(key, converter);
    }
    public static TextConverter getTextConverter(String key) {
        return text().getTextConverter(key);
    }

    // Convenience aliases to avoid long names at call sites:
    public interface CoreCameraContract { }
    public interface SBSurface  extends Ext.Surface  { }

    // =====================================================================
    // Viewport rendering facade (GPU+CPU fallback)
    // =====================================================================

    /** Facade your editor uses to render with GPU (or CPU fallback) + access input bus if desired. */
    public interface RenderingFacade {
        Renderer2D renderer();                // current renderer (GPU bridge or CPU fallback)
        void useGPU(boolean on);
        boolean isGPU();
        void invalidateTexture(RawImage img); // notify backend a RawImage changed
        void presentIfSoftware();             // no-op on GPU path
        long glfwWindow();                    // for wiring adapters
        void shutdown();
        // Optional: expose your existing input bus if you like:
        default InputManager input() { return null; }
    }

    /** Obtain the registered RenderingFacade (register via initRendering or setFacade). */
    public static RenderingFacade rendering() {
        RenderingFacade rf = as(RenderingFacade.class);
        if (rf == null) {
            throw new IllegalStateException("""
                RenderingFacade not registered. Call SBAccess.initRendering(width, height, title, inputBus)
                or SBAccess.setFacade(RenderingFacade.class, impl) during bootstrap.""");
        }
        return rf;
    }

    // ---- Convenience static shortcuts (so call sites stay terse) ----
    public static Renderer2D renderer()                  { return rendering().renderer(); }
    public static void       useGPU(boolean on)          { rendering().useGPU(on); }
    public static boolean    isGPU()                     { return rendering().isGPU(); }
    public static void       invalidateTexture(RawImage img) { rendering().invalidateTexture(img); }
    public static void       presentIfSoftware()         { rendering().presentIfSoftware(); }
    public static long       glfwWindow()                { return rendering().glfwWindow(); }
    public static void       shutdownRendering()         { rendering().shutdown(); }

    /**
     * Bootstrap a default RenderingFacade that mirrors the smoke test behavior.
     * This does not install GLFW callbacks (so your existing input system remains intact).
     */
    public static void initRendering(int width, int height, String title, InputManager inputBus) {
        setFacade(RenderingFacade.class, new DefaultRenderingFacade(width, height, title, inputBus));
    }

    // --- Default facade implementation (mirrors GpuViewportSmoke structure) ---
    private static final class DefaultRenderingFacade implements RenderingFacade {
        private final GPUBackend backend;
        private final SBGPUBackendWindows win;
        private final SoftwareRenderer2D cpu;
        private final Renderer2D gpu;
        private Renderer2D current;
        private final InputManager input;

        DefaultRenderingFacade(int width, int height, String title, InputManager inputBus) {
            this.backend = GPUFactory.create();
            this.win = (SBGPUBackendWindows) backend;
            this.win.init(title != null ? title : "ShellBound Viewport", width, height);

            this.cpu = new SoftwareRenderer2D();
            this.gpu = new GpuViewportRenderer(win);
            this.current = gpu; // GPU by default

            this.input = inputBus; // your existing bus (no callbacks set here)
        }

        @Override public Renderer2D renderer() { return current; }

        @Override public void useGPU(boolean on) { this.current = on ? gpu : cpu; }

        @Override public boolean isGPU() { return current == gpu; }

        @Override public void invalidateTexture(RawImage img) {
            if (img != null) win.invalidateTexture(img);
        }

        @Override public void presentIfSoftware() {
            if (current != cpu) return; // GPU path handles present/poll internally at end()
            RawImage frame = cpu.getFrameImage();
            int W = win.getFramebufferWidth();
            int H = win.getFramebufferHeight();

            DrawList dl = new DrawList();
            dl.beginFrame(W, H);
            long h = dl.ensureImageHandle(frame);
            dl.add(new DrawList.DrawCommand(h, 0, 0, W, H, 0xFFFFFFFF));
            dl.endFrame();

            backend.submit(dl);
            backend.present();
            win.pollEvents();
        }

        @Override public long glfwWindow() { return win.getWindow(); }

        @Override public void shutdown() { win.shutdown(); }

        @Override public InputManager input() { return input; }
    }
}
