package com.daddyzilla.sbengine.sbcore.services.rendering.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;

import com.daddyzilla.sbengine.sbcore.services.rendering.sbcolor.systemcolor.ColorObject;

/**
 * Per-frame command buffer with a tiny image registry for software/GPU replay.
 *
 * New API:
 *   - commands() -> List<CoreDrawCommand> (ALL commands, including custom ones)
 *
 * Legacy compatibility:
 *   - getCommands() -> List<DrawList.DrawCommand> (ONLY built-in draw commands)
 */
public final class DrawList {

    /** Built-in ops for the inner DrawCommand. */
    public enum Op {
        FILL_RECT,
        BLIT_IMAGE,
        // Optional GPU-side controls (supported by your GL backend)
        SET_SCISSOR,
        CLEAR_SCISSOR
    }

    /**
     * Built-in drawable command (rect, image blit, and a couple of state ops).
     * Implements CoreDrawCommand so it can live alongside custom commands.
     */
    public static final class DrawCommand implements CoreDrawCommand {
        public final Op op;
        public final int x, y, width, height;
        public final int color;        // ARGB (or 0 for SET/CLEAR ops)
        public final long imageHandle; // 0 if none (FILL_RECT/SET/CLEAR)

        /** FILL_RECT constructor (ARGB). */
        public DrawCommand(int x, int y, int width, int height, int argb) {
            this(Op.FILL_RECT, 0L, x, y, width, height, argb);
        }

        /** BLIT_IMAGE constructor (imageHandle from ensureImageHandle(...), ARGB tint). */
        public DrawCommand(long imageHandle, int x, int y, int width, int height, int argbTint) {
            this(Op.BLIT_IMAGE, imageHandle, x, y, width, height, argbTint);
        }

        /** FILL_RECT constructor using ColorObject. */
        public DrawCommand(int x, int y, int width, int height, ColorObject c) {
            this(x, y, width, height, c != null ? c.toArgb() : 0);
        }

        /** BLIT_IMAGE constructor using ColorObject tint. */
        public DrawCommand(long imageHandle, int x, int y, int width, int height, ColorObject tint) {
            this(imageHandle, x, y, width, height, tint != null ? tint.toArgb() : 0);
        }

        /** Factory: set scissor rect in pixels (top-left origin). */
        public static DrawCommand setScissor(int x, int y, int width, int height) {
            return new DrawCommand(Op.SET_SCISSOR, 0L, x, y, width, height, 0);
        }

        /** Factory: disable scissor (clears clipping). */
        public static DrawCommand clearScissor() {
            return new DrawCommand(Op.CLEAR_SCISSOR, 0L, 0, 0, 0, 0, 0);
        }

        // Core constructor
        private DrawCommand(Op op, long imageHandle, int x, int y, int width, int height, int color) {
            this.op = op;
            this.imageHandle = imageHandle;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.color = color;
        }
    }

    // ---- Command recording ----
    // Store the interface type so both built-ins and custom commands fit.
    private final ArrayList<CoreDrawCommand> cmds = new ArrayList<>();
    private boolean begun = false;
    private int frameWidth  = 1;
    private int frameHeight = 1;

    // ---- Per-frame image handle table (for software/GPU backends) ----
    private final IdentityHashMap<RawImage, Long> imageToId = new IdentityHashMap<>();
    private final HashMap<Long, RawImage> idToImage = new HashMap<>();
    private long nextId = 1L;

    // ======================
    // Frame lifecycle
    // ======================

    /** Start recording a new frame. Clears commands and image handles. */
    public void beginFrame(int width, int height) {
        if (begun) throw new IllegalStateException("beginFrame() called while already recording. Call endFrame() first.");
        this.frameWidth  = Math.max(1, width);
        this.frameHeight = Math.max(1, height);

        cmds.clear();
        imageToId.clear();
        idToImage.clear();
        nextId = 1L;

        begun = true;
    }

    /** Finish recording. After this, commands() returns an immutable view. */
    public void endFrame() {
        if (!begun) throw new IllegalStateException("endFrame() without a matching beginFrame().");
        begun = false;
    }

    /** True while recording between beginFrame() and endFrame(). */
    public boolean isRecording() { return begun; }

    // ======================
    // Commands
    // ======================

    /** Add a single command (must be between beginFrame/endFrame). */
    public void add(CoreDrawCommand cmd) {
        if (!begun) throw new IllegalStateException("beginFrame() must be called before add().");
        if (cmd != null) cmds.add(cmd);
    }

    /** Compatibility overload for code that still calls add(DrawCommand). */
    public void add(DrawCommand cmd) { add((CoreDrawCommand) cmd); }

    /** Add multiple commands. Nulls are ignored. */
    public void addAll(List<? extends CoreDrawCommand> list) {
        if (!begun) throw new IllegalStateException("beginFrame() must be called before addAll().");
        if (list == null || list.isEmpty()) return;
        for (CoreDrawCommand c : list) if (c != null) cmds.add(c);
    }

    /**
     * NEW: Immutable view of ALL recorded commands (custom + built-ins).
     * Most code should prefer this.
     */
    public List<CoreDrawCommand> commands() { return Collections.unmodifiableList(cmds); }

    /**
     * LEGACY: returns only built-in DrawCommand items (filtered snapshot).
     * Keeps old loops like: for (DrawList.DrawCommand c : dl.getCommands()) { ... }
     */
    public List<DrawCommand> getCommands() {
        if (cmds.isEmpty()) return Collections.emptyList();
        ArrayList<DrawCommand> out = new ArrayList<>(cmds.size());
        for (CoreDrawCommand c : cmds) {
            if (c instanceof DrawCommand dc) out.add(dc);
        }
        return Collections.unmodifiableList(out);
    }

    /** Number of recorded commands in the current/last frame. */
    public int commandCount() { return cmds.size(); }

    // ======================
    // Frame info
    // ======================

    public int getFrameWidth()  { return frameWidth; }
    public int getFrameHeight() { return frameHeight; }

    // ======================
    // Image handle registry (per frame)
    // ======================

    /** Ensure/return a stable id for a given image for this frame. Returns 0 for null images. */
    public long ensureImageHandle(RawImage img) {
        if (img == null) return 0L;
        Long id = imageToId.get(img);
        if (id != null) return id;

        long nid = nextId++;
        imageToId.put(img, nid);
        idToImage.put(nid, img);
        return nid;
    }

    /** Resolve an image by its handle (id) for this frame. Returns null if unknown. */
    public RawImage getImage(long id) { return idToImage.get(id); }

    // ======================
    // Utilities
    // ======================

    /** Discard current recording but keep frame size/state. */
    public void clearCurrentRecording() {
        cmds.clear();
        imageToId.clear();
        idToImage.clear();
        nextId = 1L;
    }

    @Override
    public String toString() {
        return "DrawList{frame=" + frameWidth + "x" + frameHeight +
               ", recording=" + begun +
               ", commands=" + cmds.size() + "}";
    }
}
