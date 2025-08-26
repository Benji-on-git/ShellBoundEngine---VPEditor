package com.daddyzilla.sbengine.sbcore.services.rendering.gpurendering.platform.windows;

import com.daddyzilla.sbengine.sbcore.services.rendering.core.DrawList;
import com.daddyzilla.sbengine.sbcore.services.rendering.core.RawImage;
import com.daddyzilla.sbengine.sbcore.services.rendering.gpurendering.gpurenderers.GPUBackend;

import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.glfw.GLFWFramebufferSizeCallbackI;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.system.MemoryUtil;

import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL11.*;
import static org.lwjgl.opengl.GL13.GL_TEXTURE0;
import static org.lwjgl.opengl.GL13.glActiveTexture;
import static org.lwjgl.opengl.GL15.*;
import static org.lwjgl.opengl.GL20.*;
import static org.lwjgl.system.MemoryUtil.NULL;

/**
 * Windows GPU backend using LWJGL3 + GLFW + OpenGL 2.1.
 * - VSync ON
 * - Orthographic (0..W, 0..H), top-left origin
 * - Built-ins: FILL_RECT (batched), BLIT_IMAGE (batched by texture)
 * - Optional ops: SET_SCISSOR, CLEAR_SCISSOR
 * - Persistent texture cache, plus invalidate/update helpers
 */
public final class SBGPUBackendWindows implements GPUBackend {

    private long window = 0L;
    private int fbWidth = 0;
    private int fbHeight = 0;
    private boolean inited = false;
    private volatile boolean running = false;

    private volatile DrawList lastSubmitted;

    // Per-frame alias map: drawlist handle -> texture id
    private final Map<Long, Integer> frameTex = new HashMap<>();
    // Persistent textures across frames: image identity -> texture id
    private final WeakHashMap<RawImage, Integer> texByImage = new WeakHashMap<>();

    // -------- Batched rect pipeline (GL 2.1 + GLSL 1.20) --------
    private static final int RECT_FLOATS_PER_VERTEX = 6;   // vec2 pos + vec4 color
    private static final int RECT_BYTES_PER_VERTEX  = RECT_FLOATS_PER_VERTEX * Float.BYTES;
    private int rectProg = 0, rectVbo = 0, uScreenRect = -1;
    private FloatBuffer rectBuf;

    // -------- Batched textured quad pipeline --------
    private static final int TEX_FLOATS_PER_VERTEX = 8;    // vec2 pos + vec2 uv + vec4 color
    private static final int TEX_BYTES_PER_VERTEX  = TEX_FLOATS_PER_VERTEX * Float.BYTES;
    private int texProg = 0, texVbo = 0, uScreenTex = -1, uSampler = -1;
    private FloatBuffer texBuf;
    private int currentTex = 0; // texture id for the active batch

    /** Class-specific init (your interface doesn’t declare this). */
    public void init(String title, int width, int height) {
        if (inited) return;

        GLFWErrorCallback.createPrint(System.err).set();
        if (!glfwInit()) throw new IllegalStateException("GLFW init failed");

        // --- OpenGL 2.1 context ---
        glfwDefaultWindowHints();
        glfwWindowHint(GLFW_VISIBLE, GLFW_FALSE);
        glfwWindowHint(GLFW_RESIZABLE, GLFW_TRUE);
        glfwWindowHint(GLFW_CONTEXT_VERSION_MAJOR, 2);
        glfwWindowHint(GLFW_CONTEXT_VERSION_MINOR, 1);
        glfwWindowHint(GLFW_OPENGL_PROFILE, GLFW_OPENGL_ANY_PROFILE);
        glfwWindowHint(GLFW_OPENGL_FORWARD_COMPAT, GLFW_FALSE);

        window = glfwCreateWindow(width, height, title, NULL, NULL);
        if (window == NULL) {
            glfwTerminate();
            throw new RuntimeException("Failed to create GLFW window");
        }

        glfwMakeContextCurrent(window);
        GL.createCapabilities();

        // VSync ON
        glfwSwapInterval(1);

        // Initial framebuffer size & viewport (HiDPI safe)
        int[] w = new int[1], h = new int[1];
        glfwGetFramebufferSize(window, w, h);
        fbWidth = Math.max(1, w[0] == 0 ? width : w[0]);
        fbHeight = Math.max(1, h[0] == 0 ? height : h[0]);
        glViewport(0, 0, fbWidth, fbHeight);
        setFixedFunctionOrtho(fbWidth, fbHeight); // only for fixed paths (rarely used now)

        // Enable alpha blending once
        glEnable(GL_BLEND);
        glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);

        // Typed framebuffer size callback
        glfwSetFramebufferSizeCallback(window, new GLFWFramebufferSizeCallbackI() {
            @Override
            public void invoke(long win, int newW, int newH) {
                fbWidth = Math.max(1, newW);
                fbHeight = Math.max(1, newH);
                GL11.glViewport(0, 0, fbWidth, fbHeight);
            }
        });

        initRectPipeline();
        initTexPipeline();

        glfwShowWindow(window);
        inited = true;
    }

    private void initRectPipeline() {
        String vs =
            "#version 120\n" +
            "attribute vec2 aPos;\n" +
            "attribute vec4 aColor;\n" +
            "uniform vec2 uScreen;\n" +
            "varying vec4 vColor;\n" +
            "void main(){\n" +
            "  vec2 ndc = (aPos / uScreen) * 2.0 - 1.0;\n" +
            "  gl_Position = vec4(ndc.x, -ndc.y, 0.0, 1.0);\n" +
            "  vColor = aColor;\n" +
            "}\n";
        String fs =
            "#version 120\n" +
            "varying vec4 vColor;\n" +
            "void main(){ gl_FragColor = vColor; }\n";

        rectProg = glCreateProgram();
        int v = glCreateShader(GL_VERTEX_SHADER); glShaderSource(v, vs); glCompileShader(v);
        if (glGetShaderi(v, GL_COMPILE_STATUS) == GL_FALSE) throw new RuntimeException(glGetShaderInfoLog(v));
        int f = glCreateShader(GL_FRAGMENT_SHADER); glShaderSource(f, fs); glCompileShader(f);
        if (glGetShaderi(f, GL_COMPILE_STATUS) == GL_FALSE) throw new RuntimeException(glGetShaderInfoLog(f));
        glAttachShader(rectProg, v); glAttachShader(rectProg, f);
        glBindAttribLocation(rectProg, 0, "aPos");
        glBindAttribLocation(rectProg, 1, "aColor");
        glLinkProgram(rectProg);
        if (glGetProgrami(rectProg, GL_LINK_STATUS) == GL_FALSE) throw new RuntimeException(glGetProgramInfoLog(rectProg));
        glDeleteShader(v); glDeleteShader(f);

        uScreenRect = glGetUniformLocation(rectProg, "uScreen");

        rectVbo = glGenBuffers();
        rectBuf = MemoryUtil.memAllocFloat(36 * 256); // ~256 rects initially
    }

    private void initTexPipeline() {
        String vs =
            "#version 120\n" +
            "attribute vec2 aPos;\n" +
            "attribute vec2 aUV;\n" +
            "attribute vec4 aColor;\n" +
            "uniform vec2 uScreen;\n" +
            "varying vec2 vUV;\n" +
            "varying vec4 vColor;\n" +
            "void main(){\n" +
            "  vec2 ndc = (aPos / uScreen) * 2.0 - 1.0;\n" +
            "  gl_Position = vec4(ndc.x, -ndc.y, 0.0, 1.0);\n" +
            "  vUV = aUV; vColor = aColor;\n" +
            "}\n";
        String fs =
            "#version 120\n" +
            "uniform sampler2D uTex;\n" +
            "varying vec2 vUV;\n" +
            "varying vec4 vColor;\n" +
            "void main(){ gl_FragColor = texture2D(uTex, vUV) * vColor; }\n";

        texProg = glCreateProgram();
        int v = glCreateShader(GL_VERTEX_SHADER); glShaderSource(v, vs); glCompileShader(v);
        if (glGetShaderi(v, GL_COMPILE_STATUS) == GL_FALSE) throw new RuntimeException(glGetShaderInfoLog(v));
        int f = glCreateShader(GL_FRAGMENT_SHADER); glShaderSource(f, fs); glCompileShader(f);
        if (glGetShaderi(f, GL_COMPILE_STATUS) == GL_FALSE) throw new RuntimeException(glGetShaderInfoLog(f));
        glAttachShader(texProg, v); glAttachShader(texProg, f);
        glBindAttribLocation(texProg, 0, "aPos");
        glBindAttribLocation(texProg, 1, "aUV");
        glBindAttribLocation(texProg, 2, "aColor");
        glLinkProgram(texProg);
        if (glGetProgrami(texProg, GL_LINK_STATUS) == GL_FALSE) throw new RuntimeException(glGetProgramInfoLog(texProg));
        glDeleteShader(v); glDeleteShader(f);

        uScreenTex = glGetUniformLocation(texProg, "uScreen");
        uSampler   = glGetUniformLocation(texProg, "uTex");

        texVbo = glGenBuffers();
        texBuf = MemoryUtil.memAllocFloat(48 * 256); // ~256 quads initially
        currentTex = 0;
    }

    @Override
    public void run() {
        if (!inited) throw new IllegalStateException("Call init(...) before run().");
        running = true;
        while (running && !glfwWindowShouldClose(window)) {
            present();
            glfwPollEvents();
        }
    }

    @Override
    public void present() {
        glClearColor(0.10f, 0.14f, 0.22f, 1.0f);
        glClear(GL_COLOR_BUFFER_BIT);

        renderLastSubmitted();

        glfwSwapBuffers(window);

        // Per-frame alias map only; persistent textures stay alive
        frameTex.clear();
        currentTex = 0;
    }

    @Override
    public void submit(DrawList drawList) {
        this.lastSubmitted = drawList;
    }

    public void shutdown() {
        running = false;

        if (rectVbo != 0) { glDeleteBuffers(rectVbo); rectVbo = 0; }
        if (rectProg != 0) { glDeleteProgram(rectProg); rectProg = 0; }
        if (rectBuf != null) { MemoryUtil.memFree(rectBuf); rectBuf = null; }

        if (texVbo != 0) { glDeleteBuffers(texVbo); texVbo = 0; }
        if (texProg != 0) { glDeleteProgram(texProg); texProg = 0; }
        if (texBuf != null) { MemoryUtil.memFree(texBuf); texBuf = null; }
        currentTex = 0;

        // Destroy persistent textures
        if (!texByImage.isEmpty()) {
            for (Integer texId : texByImage.values()) {
                if (texId != null && texId != 0) glDeleteTextures(texId);
            }
            texByImage.clear();
        }

        if (window != 0L) { glfwDestroyWindow(window); window = 0L; }
        glfwTerminate();

        GLFWErrorCallback cb = glfwSetErrorCallback(null);
        if (cb != null) cb.free();

        inited = false;
    }

    // --- Input helpers ---

    public void requestClose() {
        running = false;
        if (window != 0L) glfwSetWindowShouldClose(window, true);
    }
    public boolean shouldClose() { return window == 0L || glfwWindowShouldClose(window); }
    public void pollEvents() { glfwPollEvents(); }
    public long getWindow() { return window; }
    public int getFramebufferWidth() { return fbWidth; }
    public int getFramebufferHeight() { return fbHeight; }

    // --- Texture lifetime helpers ---

    /** Delete a cached GL texture for this SBRawImage (re-uploaded next time it is used). */
    public void invalidateTexture(RawImage img) {
        if (img == null) return;
        Integer tex = texByImage.remove(img);
        if (tex != null && tex != 0) glDeleteTextures(tex);
    }

    /** Update existing GL texture from image pixels (creates if missing). */
    public void updateTexture(RawImage img) {
        if (img == null) return;
        Integer tex = texByImage.get(img);
        if (tex == null || tex == 0) {
            tex = uploadTextureFrom(img);
            texByImage.put(img, tex);
            return;
        }
        // If size matches, sub-image; else recreate
        int iw = img.getWidth(), ih = img.getHeight();
        glBindTexture(GL_TEXTURE_2D, tex);
        ByteBuffer buf = argbToRgba(img);
        GL11.glTexImage2D(GL_TEXTURE_2D, 0, GL11.GL_RGBA, iw, ih, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, buf);
        glBindTexture(GL_TEXTURE_2D, 0);
        MemoryUtil.memFree(buf);
    }

    // --- Rendering ---

    private static void setFixedFunctionOrtho(int w, int h) {
        glMatrixMode(GL_PROJECTION); glLoadIdentity();
        GL11.glOrtho(0.0, w, h, 0.0, -1.0, 1.0);
        glMatrixMode(GL_MODELVIEW); glLoadIdentity();
    }

    private void renderLastSubmitted() {
        DrawList dl = lastSubmitted;
        if (dl == null) return;

        rectBuf.clear();
        texBuf.clear();
        currentTex = 0;

        for (DrawList.DrawCommand cmd : dl.getCommands()) {
            if (cmd.op == DrawList.Op.FILL_RECT) {
                batchRect(cmd.x, cmd.y, cmd.width, cmd.height, cmd.color);
                continue;
            }

            // Preserve order: flush rects before non-rects
            flushRectBatch();

            if (cmd.op == DrawList.Op.BLIT_IMAGE) {
                int tex = resolveTexture(dl, cmd.imageHandle);
                if (tex == 0) continue;
                if (currentTex != tex) {
                    flushTexBatch(); // draw previous texture batch
                    currentTex = tex;
                }
                batchTexturedQuad(cmd.x, cmd.y, cmd.width, cmd.height, cmd.color);
                continue;
            }

            // Optional ops by name
            String name = cmd.op.name();
            if ("SET_SCISSOR".equals(name)) {
                flushRectBatch();
                flushTexBatch();
                setScissor(cmd.x, cmd.y, cmd.width, cmd.height);
            } else if ("CLEAR_SCISSOR".equals(name)) {
                flushRectBatch();
                flushTexBatch();
                glDisable(GL_SCISSOR_TEST);
            }
        }

        flushRectBatch();
        flushTexBatch();
    }

    private void setScissor(int x, int y, int w, int h) {
        int sx = Math.max(0, x);
        int sy = Math.max(0, y);
        int sw = Math.max(0, w);
        int sh = Math.max(0, h);
        int glY = fbHeight - (sy + sh);
        glEnable(GL_SCISSOR_TEST);
        glScissor(sx, Math.max(0, glY), sw, sh);
    }

    // --- Batched rects ---

    private void batchRect(int x, int y, int w, int h, int argb) {
        if (w <= 0 || h <= 0) return;
        float a = ((argb >>> 24) & 0xFF) / 255f;
        float r = ((argb >>> 16) & 0xFF) / 255f;
        float g = ((argb >>>  8) & 0xFF) / 255f;
        float b = ( argb         & 0xFF) / 255f;

        float x0 = x, y0 = y, x1 = x + w, y1 = y + h;
        ensureRectCapacity(6 * RECT_FLOATS_PER_VERTEX);
        // 2 triangles
        putRectVertex(x0, y0, r,g,b,a);
        putRectVertex(x1, y0, r,g,b,a);
        putRectVertex(x1, y1, r,g,b,a);
        putRectVertex(x0, y0, r,g,b,a);
        putRectVertex(x1, y1, r,g,b,a);
        putRectVertex(x0, y1, r,g,b,a);
    }

    private void putRectVertex(float x, float y, float r, float g, float b, float a) {
        rectBuf.put(x).put(y).put(r).put(g).put(b).put(a);
    }

    private void ensureRectCapacity(int neededFloats) {
        if (rectBuf.remaining() >= neededFloats) return;
        int newCap = Math.max(rectBuf.capacity() * 2, rectBuf.capacity() + neededFloats);
        FloatBuffer nb = MemoryUtil.memAllocFloat(newCap);
        rectBuf.flip(); nb.put(rectBuf); MemoryUtil.memFree(rectBuf); rectBuf = nb;
    }

    private void flushRectBatch() {
        if (rectBuf.position() == 0) return;
        rectBuf.flip();

        glUseProgram(rectProg);
        glUniform2f(uScreenRect, (float) fbWidth, (float) fbHeight);

        glBindBuffer(GL_ARRAY_BUFFER, rectVbo);
        glBufferData(GL_ARRAY_BUFFER, rectBuf, GL_STREAM_DRAW);

        glEnableVertexAttribArray(0);
        glVertexAttribPointer(0, 2, GL_FLOAT, false, RECT_BYTES_PER_VERTEX, 0L);

        glEnableVertexAttribArray(1);
        glVertexAttribPointer(1, 4, GL_FLOAT, false, RECT_BYTES_PER_VERTEX, 2L * Float.BYTES);

        glDrawArrays(GL_TRIANGLES, 0, rectBuf.remaining() / RECT_FLOATS_PER_VERTEX);

        glDisableVertexAttribArray(1);
        glDisableVertexAttribArray(0);
        glBindBuffer(GL_ARRAY_BUFFER, 0);
        glUseProgram(0);

        rectBuf.clear();
    }

    // --- Batched textured quads ---

    private int resolveTexture(DrawList dl, long handle) {
        if (handle == 0) return 0;
        int tex = frameTex.getOrDefault(handle, 0);
        if (tex != 0) return tex;

        RawImage img = dl.getImage(handle);
        if (img == null) return 0;
        Integer cached = texByImage.get(img);
        if (cached == null || cached == 0) {
            tex = uploadTextureFrom(img);
            texByImage.put(img, tex);
        } else {
            tex = cached;
        }
        frameTex.put(handle, tex);
        return tex;
    }

    private void batchTexturedQuad(int x, int y, int w, int h, int argbTint) {
        if (w <= 0 || h <= 0) return;
        float a = ((argbTint >>> 24) & 0xFF) / 255f;
        float r = ((argbTint >>> 16) & 0xFF) / 255f;
        float g = ((argbTint >>>  8) & 0xFF) / 255f;
        float b = ( argbTint         & 0xFF) / 255f;

        float x0 = x, y0 = y, x1 = x + w, y1 = y + h;
        float u0 = 0f, v0 = 0f, u1 = 1f, v1 = 1f;

        ensureTexCapacity(6 * TEX_FLOATS_PER_VERTEX);
        // tri 1
        putTexVertex(x0,y0, u0,v0, r,g,b,a);
        putTexVertex(x1,y0, u1,v0, r,g,b,a);
        putTexVertex(x1,y1, u1,v1, r,g,b,a);
        // tri 2
        putTexVertex(x0,y0, u0,v0, r,g,b,a);
        putTexVertex(x1,y1, u1,v1, r,g,b,a);
        putTexVertex(x0,y1, u0,v1, r,g,b,a);
    }

    private void putTexVertex(float x, float y, float u, float v, float r, float g, float b, float a) {
        texBuf.put(x).put(y).put(u).put(v).put(r).put(g).put(b).put(a);
    }

    private void ensureTexCapacity(int neededFloats) {
        if (texBuf.remaining() >= neededFloats) return;
        int newCap = Math.max(texBuf.capacity() * 2, texBuf.capacity() + neededFloats);
        FloatBuffer nb = MemoryUtil.memAllocFloat(newCap);
        texBuf.flip(); nb.put(texBuf); MemoryUtil.memFree(texBuf); texBuf = nb;
    }

    private void flushTexBatch() {
        if (texBuf.position() == 0 || currentTex == 0) { texBuf.clear(); return; }
        texBuf.flip();

        glUseProgram(texProg);
        glUniform2f(uScreenTex, (float) fbWidth, (float) fbHeight);
        glActiveTexture(GL_TEXTURE0);
        glBindTexture(GL_TEXTURE_2D, currentTex);
        glUniform1i(uSampler, 0);

        glBindBuffer(GL_ARRAY_BUFFER, texVbo);
        glBufferData(GL_ARRAY_BUFFER, texBuf, GL_STREAM_DRAW);

        glEnableVertexAttribArray(0); // aPos
        glVertexAttribPointer(0, 2, GL_FLOAT, false, TEX_BYTES_PER_VERTEX, 0L);

        glEnableVertexAttribArray(1); // aUV
        glVertexAttribPointer(1, 2, GL_FLOAT, false, TEX_BYTES_PER_VERTEX, 2L * Float.BYTES);

        glEnableVertexAttribArray(2); // aColor
        glVertexAttribPointer(2, 4, GL_FLOAT, false, TEX_BYTES_PER_VERTEX, 4L * Float.BYTES);

        glDrawArrays(GL_TRIANGLES, 0, texBuf.remaining() / TEX_FLOATS_PER_VERTEX);

        glDisableVertexAttribArray(2);
        glDisableVertexAttribArray(1);
        glDisableVertexAttribArray(0);
        glBindBuffer(GL_ARRAY_BUFFER, 0);
        glBindTexture(GL_TEXTURE_2D, 0);
        glUseProgram(0);

        texBuf.clear();
    }

    // --- Texture upload ---

    /** Upload ARGB int[] to a GL_RGBA texture; returns GL texture id. */
    private static int uploadTextureFrom(RawImage img) {
        int iw = img.getWidth();
        int ih = img.getHeight();
        ByteBuffer buf = argbToRgba(img);

        int tex = glGenTextures();
        glBindTexture(GL_TEXTURE_2D, tex);
        glTexParameteri(GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
        glTexParameteri(GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
        glTexParameteri(GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_CLAMP);
        glTexParameteri(GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL11.GL_CLAMP);
        GL11.glTexImage2D(GL_TEXTURE_2D, 0, GL11.GL_RGBA, iw, ih, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, buf);
        glBindTexture(GL_TEXTURE_2D, 0);
        MemoryUtil.memFree(buf);
        return tex;
    }

    private static ByteBuffer argbToRgba(RawImage img) {
        int iw = img.getWidth();
        int ih = img.getHeight();
        int[] src = img.getPixels();
        ByteBuffer buf = MemoryUtil.memAlloc(iw * ih * 4);
        for (int i = 0, n = src.length; i < n; i++) {
            int p = src[i];
            byte a = (byte)((p >>> 24) & 0xFF);
            byte r = (byte)((p >>> 16) & 0xFF);
            byte g = (byte)((p >>>  8) & 0xFF);
            byte b = (byte)( p         & 0xFF);
            buf.put(r).put(g).put(b).put(a);
        }
        buf.flip();
        return buf;
    }
}
