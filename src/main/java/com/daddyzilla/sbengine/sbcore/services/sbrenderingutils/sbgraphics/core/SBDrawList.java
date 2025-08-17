package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;

/**
 * Per-frame command buffer with a tiny image registry for software replay.
 *
 * New API:
 *   - commands() -> List<SBDrawCommand> (ALL commands, including custom ones)
 *
 * Legacy compatibility:
 *   - getCommands() -> List<SBDrawList.DrawCommand> (ONLY built-in draw commands)
 */
public final class SBDrawList {

    /** Built-in ops for the inner DrawCommand. */
    public enum Op { FILL_RECT, BLIT_IMAGE }

    /**
     * Built-in drawable command (rect or image blit).
     * Implements SBDrawCommand so it can live alongside custom commands.
     */
    public static final class DrawCommand implements SBDrawCommand {
        public final Op op;
        public final int x, y, width, height;
        public final int color;        // ARGB
        public final long imageHandle; // 0 if none (for FILL_RECT)

        /** FILL_RECT constructor (ARGB). */
        public DrawCommand(int x, int y, int width, int height, int argb) {
            this.op = Op.FILL_RECT;
            this.x = x; this.y = y; this.width = width; this.height = height;
            this.color = argb;
            this.imageHandle = 0L;
        }

        /** BLIT_IMAGE constructor (imageHandle from ensureImageHandle(...), ARGB tint). */
        public DrawCommand(long imageHandle, int x, int y, int width, int height, int argbTint) {
            this.op = Op.BLIT_IMAGE;
            this.x = x; this.y = y; this.width = width; this.height = height;
            this.color = argbTint;
            this.imageHandle = imageHandle;
        }

        // When SBColor exists in sbgraphics.color, you can add:
        // public DrawCommand(int x, int y, int w, int h, SBColor c) { this(x, y, w, h, c.toARGB()); }
        // public DrawCommand(long img, int x, int y, int w, int h, SBColor tint) { this(img, x, y, w, h, tint.toARGB()); }
    }

    // ---- Command recording ----
    private final ArrayList<SBDrawCommand> cmds = new ArrayList<>();
    private boolean begun = false;
    private int frameWidth  = 1;
    private int frameHeight = 1;

    // ---- Per-frame image handle table (for software backends) ----
    private final IdentityHashMap<SBRawImage, Long> imageToId = new IdentityHashMap<>();
    private final HashMap<Long, SBRawImage> idToImage = new HashMap<>();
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
    public void add(SBDrawCommand cmd) {
        if (!begun) throw new IllegalStateException("beginFrame() must be called before add().");
        if (cmd != null) cmds.add(cmd);
    }

    /** Compatibility overload for code that still calls add(DrawCommand). */
    public void add(DrawCommand cmd) { add((SBDrawCommand) cmd); }

    /** Add multiple commands. Nulls are ignored. */
    public void addAll(List<? extends SBDrawCommand> list) {
        if (!begun) throw new IllegalStateException("beginFrame() must be called before addAll().");
        if (list == null || list.isEmpty()) return;
        for (SBDrawCommand c : list) if (c != null) cmds.add(c);
    }

    /**
     * NEW: Immutable view of ALL recorded commands (custom + built-ins).
     * Most code should prefer this.
     */
    public List<SBDrawCommand> commands() { return Collections.unmodifiableList(cmds); }

    /**
     * LEGACY: returns only built-in DrawCommand items (filtered snapshot).
     * Use this to keep old loops like:
     *   for (SBDrawList.DrawCommand c : drawList.getCommands()) { ... }
     */
    public List<DrawCommand> getCommands() {
        if (cmds.isEmpty()) return Collections.emptyList();
        ArrayList<DrawCommand> out = new ArrayList<>(cmds.size());
        for (SBDrawCommand c : cmds) {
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
    public long ensureImageHandle(SBRawImage img) {
        if (img == null) return 0L;
        Long id = imageToId.get(img);
        if (id != null) return id;

        long nid = nextId++;
        imageToId.put(img, nid);
        idToImage.put(nid, img);
        return nid;
    }

    /** Resolve an image by its handle (id) for this frame. Returns null if unknown. */
    public SBRawImage getImage(long id) { return idToImage.get(id); }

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
        return "SBDrawList{frame=" + frameWidth + "x" + frameHeight +
               ", recording=" + begun +
               ", commands=" + cmds.size() + "}";
    }
}
