package com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics;

import java.util.*;

/** Per-frame command buffer with a tiny image registry for software replay. */
public final class NewSBDrawList {

    private final ArrayList<NewSBDrawCommand> cmds = new ArrayList<>();
    private int frameWidth, frameHeight;
    private boolean begun = false;

    // Simple resource table so software backend can resolve SBRawImage by handle
    private final IdentityHashMap<SBRawImage, Long> imageToId = new IdentityHashMap<>();
    private final HashMap<Long, SBRawImage> idToImage = new HashMap<>();
    private long nextId = 1L;

    public void beginFrame(int width, int height) {
        this.frameWidth = Math.max(1, width);
        this.frameHeight = Math.max(1, height);
        this.cmds.clear();
        this.begun = true;
    }

    public void add(NewSBDrawCommand cmd) {
        if (!begun) throw new IllegalStateException("beginFrame() must be called before add()");
        if (cmd != null) cmds.add(cmd);
    }

    public void endFrame() {
        if (!begun) throw new IllegalStateException("endFrame() without beginFrame()");
        this.begun = false;
    }

    public int getFrameWidth()  { return frameWidth; }
    public int getFrameHeight() { return frameHeight; }
    public List<NewSBDrawCommand> commands() { return Collections.unmodifiableList(cmds); }

    /** Ensure/return a stable id for a given image for this frame. */
    public long ensureImageHandle(SBRawImage img) {
        if (img == null) return 0L;
        Long id = imageToId.get(img);
        if (id != null) return id;
        long nid = nextId++;
        imageToId.put(img, nid);
        idToImage.put(nid, img);
        return nid;
    }
    public SBRawImage getImage(long id) { return idToImage.get(id); }
}
