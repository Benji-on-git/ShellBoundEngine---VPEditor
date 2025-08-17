package com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.commands;

import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.core.SBDrawCommand;

/**
 * Textured quad. textureId is backend-defined:
 *  - Software backend: id mapped to SBRawImage via NewSBDrawList registry
 *  - GPU backend: id mapped to a GPU texture/atlas
 */
public final class DrawImageCommand implements SBDrawCommand {
    public final long textureId;
    public final float sx, sy, sw, sh;
    public final float dx, dy, dw, dh;

    public DrawImageCommand(long textureId, float sx, float sy, float sw, float sh,
                               float dx, float dy, float dw, float dh) {
        this.textureId = textureId;
        this.sx = sx; this.sy = sy; this.sw = sw; this.sh = sh;
        this.dx = dx; this.dy = dy; this.dw = dw; this.dh = dh;
    }
}
