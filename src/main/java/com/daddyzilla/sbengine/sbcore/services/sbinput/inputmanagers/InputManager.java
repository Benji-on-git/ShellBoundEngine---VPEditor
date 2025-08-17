package com.daddyzilla.sbengine.sbcore.services.sbinput.inputmanagers;

import java.util.*;

import com.daddyzilla.sbengine.sbcore.services.sbinput.inputlibrarys.KBLib;
import com.daddyzilla.sbengine.sbcore.services.sbinput.inputlibrarys.MSLib;

/**
 * inputmanager — strict façade for input. Owns KBLib (keyboard) and MSLib (mouse)
 * and does NOT expose them. All callers use inputmanager only.
 *
 * Per-frame usage:
 *   input.beginFrame();
 *   // feed events: input.pushEvent(...)
 *   // read: input.is(...), input.axis(...), input.router().action("ctx.act").isDown()
 *   input.endFrame();
 */
public final class InputManager {

    /* =========================
     * Canonical normalized codes
     * ========================= */
    public static final class KB {
        private KB() {}
        public static final String A="kb.A",B="kb.B",C="kb.C",D="kb.D",E="kb.E",F="kb.F",G="kb.G",H="kb.H",
                                   I="kb.I",J="kb.J",K="kb.K",L="kb.L",M="kb.M",N="kb.N",O="kb.O",P="kb.P",
                                   Q="kb.Q",R="kb.R",S="kb.S",T="kb.T",U="kb.U",V="kb.V",W="kb.W",X="kb.X",
                                   Y="kb.Y",Z="kb.Z";
        public static final String UP="kb.UP",DOWN="kb.DOWN",LEFT="kb.LEFT",RIGHT="kb.RIGHT";
        public static final String SHIFT="kb.SHIFT",CTRL="kb.CTRL",ALT="kb.ALT";
        public static final String SPACE="kb.SPACE",ENTER="kb.ENTER",ESC="kb.ESC";
        public static final String MINUS="kb.MINUS",EQUAL="kb.EQUAL",NUM_PLUS="kb.NUM_PLUS",NUM_MINUS="kb.NUM_MINUS";
        public static final String DIGIT0="kb.DIGIT0",DIGIT1="kb.DIGIT1",DIGIT2="kb.DIGIT2",DIGIT3="kb.DIGIT3",
                                   DIGIT4="kb.DIGIT4",DIGIT5="kb.DIGIT5",DIGIT6="kb.DIGIT6",DIGIT7="kb.DIGIT7",
                                   DIGIT8="kb.DIGIT8",DIGIT9="kb.DIGIT9";
    }

    public static final class MS {
        private MS() {}
        public static final String LMB="ms.LMB", MMB="ms.MMB", RMB="ms.RMB";
        public static final String Wheel="ms.Wheel"; // +up/-down accumulated per frame
        public static final String MoveX="ms.MoveX", MoveY="ms.MoveY"; // accumulated per frame
        public static final String PosX="ms.PosX",  PosY="ms.PosY";    // absolute pos (if known)
    }

    /* ==============
     * Unified Events
     * ============== */
    public enum EventType {
        KEY_DOWN, KEY_UP,
        MOUSE_DOWN, MOUSE_UP,
        MOUSE_WHEEL,
        MOUSE_MOVE
    }

    public static final class Event {
        public final EventType type;
        public final String code;  // "kb.*" or button "ms.*"
        public final float value;  // wheel amount or generic value
        public final float x, y;   // absolute mouse pos (if known)
        public final float dx, dy; // deltas for move

        public Event(EventType type, String code) {
            this(type, code, 0f, Float.NaN, Float.NaN, 0f, 0f);
        }
        public Event(EventType type, String code, float value) {
            this(type, code, value, Float.NaN, Float.NaN, 0f, 0f);
        }
        public Event(EventType type, String code, float value, float x, float y, float dx, float dy) {
            this.type = type;
            this.code = code;
            this.value = value;
            this.x = x;
            this.y = y;
            this.dx = dx;
            this.dy = dy;
        }
    }

    /* =================================
     * Internal subsystems (not exposed)
     * ================================= */
    private final KBLib kb = new KBLib();
    private final MSLib ms = new MSLib();

    /* ==============
     * Frame control
     * ============== */
    public void beginFrame() {
        kb.beginFrame();
        ms.beginFrame();
    }

    public void endFrame() {
        kb.endFrame();
        ms.endFrame();
    }

    /* =====================
     * Event feeding (unify)
     * ===================== */
    public void pushEvent(Event e) {
        switch (e.type) {
            case KEY_DOWN:    kb.down(e.code); break;
            case KEY_UP:      kb.up(e.code);   break;

            case MOUSE_DOWN:  ms.down(e.code); break;
            case MOUSE_UP:    ms.up(e.code);   break;

            case MOUSE_WHEEL: ms.wheel(e.value); break;

            case MOUSE_MOVE:
                if (!Float.isNaN(e.x) && !Float.isNaN(e.y)) {
                    ms.moveTo(e.x, e.y, e.dx, e.dy);
                } else {
                    ms.move(e.dx, e.dy);
                }
                break;
        }
    }

    /* ==================================================
     * Unified polling (prefix-aware: "kb.*" vs. "ms.*")
     * ================================================== */
    public boolean is(String code) {
        if (code == null) return false;
        if (code.startsWith("kb.")) return kb.isDown(code);
        if (code.startsWith("ms.")) return ms.isDown(code);
        return false;
    }

    public boolean justPressed(String code) {
        if (code == null) return false;
        if (code.startsWith("kb.")) return kb.justPressed(code);
        if (code.startsWith("ms.")) return ms.justPressed(code);
        return false;
    }

    public boolean justReleased(String code) {
        if (code == null) return false;
        if (code.startsWith("kb.")) return kb.justReleased(code);
        if (code.startsWith("ms.")) return ms.justReleased(code);
        return false;
    }

    /** Axis values for mouse streams (Wheel/MoveX/MoveY). */
    public float axis(String code) {
        if (code == null) return 0f;
        if (code.startsWith("ms.")) return ms.axis(code);
        return 0f;
    }

    /** Absolute values like PosX/PosY (mouse). */
    public float value(String code) {
        if (code == null) return 0f;
        if (code.startsWith("ms.")) return ms.value(code);
        return 0f;
    }

    /* ========================================
     * Actions & simple context-aware routing
     * ======================================== */
    public static final class Binding {
        final Set<String> codes = new LinkedHashSet<>();
        public Binding to(String... prefixCodes) {
            if (prefixCodes != null) codes.addAll(Arrays.asList(prefixCodes));
            return this;
        }
    }

    public static final class AxisBinding {
        String code;
        public AxisBinding to(String prefixCode) { this.code = prefixCode; return this; }
    }

    public static final class ActionHandle {
        private final InputManager input;
        private final String actionName;
        ActionHandle(InputManager input, String actionName) {
            this.input = input;
            this.actionName = actionName;
        }
        public boolean isDown()      { return input.router.isActionDown(actionName); }
        public boolean wasPressed()  { return input.router.wasActionPressed(actionName); }
        public boolean wasReleased() { return input.router.wasActionReleased(actionName); }
        public float axis()          { return input.router.axisOf(actionName); }
    }

    public static final class Router {
        private final InputManager input;

        private final Map<String, Binding>    digital = new HashMap<>();
        private final Map<String, AxisBinding> axial  = new HashMap<>();

        private final LinkedHashSet<String> enabledContexts = new LinkedHashSet<>();

        Router(InputManager input) { this.input = input; }

        public void enableContext(String name)  { if (name != null) enabledContexts.add(name); }
        public void disableContext(String name) { if (name != null) enabledContexts.remove(name); }
        public void clearContexts()             { enabledContexts.clear(); }

        /** Map a digital action (press/release). */
        public Binding map(String actionName) {
            Binding b = digital.get(actionName);
            if (b == null) {
                b = new Binding();
                digital.put(actionName, b);
            }
            return b;
        }

        /** Map an axis action (float). */
        public AxisBinding mapAxis(String actionName) {
            AxisBinding a = axial.get(actionName);
            if (a == null) {
                a = new AxisBinding();
                axial.put(actionName, a);
            }
            return a;
        }

        /** Get a handle to poll an action. */
        public ActionHandle action(String actionName) {
            return new ActionHandle(input, actionName);
        }

        /* ------ Resolution helpers ------ */
        private boolean contextEnabledFor(String actionName) {
            if (actionName == null) return false;
            int dot = actionName.indexOf('.');
            if (dot < 0) return true; // global action
            String ctx = actionName.substring(0, dot);
            return enabledContexts.contains(ctx);
        }

        boolean isActionDown(String actionName) {
            if (!contextEnabledFor(actionName)) return false;
            Binding b = digital.get(actionName);
            if (b == null) return false;
            for (String code : b.codes) if (input.is(code)) return true;
            return false;
        }

        boolean wasActionPressed(String actionName) {
            if (!contextEnabledFor(actionName)) return false;
            Binding b = digital.get(actionName);
            if (b == null) return false;
            for (String code : b.codes) if (input.justPressed(code)) return true;
            return false;
        }

        boolean wasActionReleased(String actionName) {
            if (!contextEnabledFor(actionName)) return false;
            Binding b = digital.get(actionName);
            if (b == null) return false;
            for (String code : b.codes) if (input.justReleased(code)) return true;
            return false;
        }

        float axisOf(String actionName) {
            if (!contextEnabledFor(actionName)) return 0f;
            AxisBinding a = axial.get(actionName);
            if (a == null || a.code == null) return 0f;
            return input.axis(a.code);
        }
    }

    private final Router router = new Router(this);
    public Router router() { return router; }

    /* ===========================
     * Convenience event factories
     * =========================== */
    // Keyboard
    public static Event keyDown(String kbCode) { return new Event(EventType.KEY_DOWN, kbCode); }
    public static Event keyUp(String kbCode)   { return new Event(EventType.KEY_UP, kbCode); }

    // Mouse buttons
    public static Event mouseDown(String msButton) { return new Event(EventType.MOUSE_DOWN, msButton); }
    public static Event mouseUp(String msButton)   { return new Event(EventType.MOUSE_UP, msButton); }

    // Wheel (+up / -down)
    public static Event wheel(float amount) { return new Event(EventType.MOUSE_WHEEL, MS.Wheel, amount); }

    // Move (deltas; optional absolute)
    public static Event move(float dx, float dy) { return new Event(EventType.MOUSE_MOVE, "ms.Move", 0f, Float.NaN, Float.NaN, dx, dy); }
    public static Event moveTo(float x, float y, float dx, float dy) { return new Event(EventType.MOUSE_MOVE, "ms.Move", 0f, x, y, dx, dy); }
}
