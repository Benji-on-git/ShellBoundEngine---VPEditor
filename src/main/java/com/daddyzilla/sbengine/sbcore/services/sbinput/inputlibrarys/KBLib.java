package com.daddyzilla.sbengine.sbcore.services.sbinput.inputlibrarys;

import java.util.HashSet;
import java.util.Set;

/**
 * KBLib — internal keyboard state machine.
 * Stores its own data and exposes a minimal API for inputmanager.
 *
 * All keys are identified by normalized codes "kb.*" (e.g., "kb.W", "kb.SHIFT").
 */
public final class KBLib {

    // Current held keys
    private final Set<String> down = new HashSet<>();

    // Per-frame edges
    private final Set<String> pressed = new HashSet<>();
    private final Set<String> released = new HashSet<>();

    /** Clear per-frame edges (call at frame start). */
    public void beginFrame() {
        pressed.clear();
        released.clear();
    }

    /** Reserved for future transitions (noop for now). */
    public void endFrame() {
        // no-op
    }

    /** Mark a key down. Sets pressed on first transition this frame. */
    public void down(String kbCode) {
        if (kbCode == null || !kbCode.startsWith("kb.")) return;
        if (down.add(kbCode)) {
            pressed.add(kbCode);
        }
    }

    /** Mark a key up. Sets released if it was down. */
    public void up(String kbCode) {
        if (kbCode == null || !kbCode.startsWith("kb.")) return;
        if (down.remove(kbCode)) {
            released.add(kbCode);
        }
    }

    /** Is the key currently held? */
    public boolean isDown(String kbCode) {
        return kbCode != null && down.contains(kbCode);
    }

    /** Was the key pressed (edge) this frame? */
    public boolean justPressed(String kbCode) {
        return kbCode != null && pressed.contains(kbCode);
    }

    /** Was the key released (edge) this frame? */
    public boolean justReleased(String kbCode) {
        return kbCode != null && released.contains(kbCode);
    }
}
