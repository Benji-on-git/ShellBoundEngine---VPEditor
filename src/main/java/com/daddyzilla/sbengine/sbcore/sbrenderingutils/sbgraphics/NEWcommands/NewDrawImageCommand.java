package com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.NEWcommands;

import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.NewSBDrawCommand;

/**
 * Textured quad. textureId is backend-defined:
 *  - Software backend: id mapped to SBRawImage via NewSBDrawList registry
 *  - GPU backend: id mapped to a GPU texture/atlas
 */
public final class NewDrawImageCommand implements NewSBDrawCommand {
    public final long textureId;
    public final float sx, sy, sw, sh;
    public final float dx, dy, dw, dh;

    public NewDrawImageCommand(long textureId, float sx, float sy, float sw, float sh,
                               float dx, float dy, float dw, float dh) {
        this.textureId = textureId;
        this.sx = sx; this.sy = sy; this.sw = sw; this.sh = sh;
        this.dx = dx; this.dy = dy; this.dw = dw; this.dh = dh;
    }
}
