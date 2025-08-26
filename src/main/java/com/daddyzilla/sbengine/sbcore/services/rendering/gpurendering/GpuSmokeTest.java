package com.daddyzilla.sbengine.sbcore.services.rendering.gpurendering;

import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.opengl.*;
import org.lwjgl.system.MemoryUtil;

import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.List;

public final class GpuSmokeTest {

    // ---------- Minimal draw-list (rects only) ----------
    static final class DrawList {
        static final class Rect {
            final int x, y, w, h, argb;
            Rect(int x, int y, int w, int h, int argb){ this.x=x; this.y=y; this.w=w; this.h=h; this.argb=argb; }
        }
        private final List<Rect> rects = new ArrayList<>();
        void beginFrame(){ rects.clear(); }
        void addRect(int x, int y, int w, int h, int argb){ rects.add(new Rect(x,y,w,h,argb)); }
        void endFrame(){}
        List<Rect> rects(){ return rects; }
    }

    // ---------- GL objects ----------
    private static int vao, vbo;
    private static int prog, uScreenLoc;

    private static boolean scissorEnabled = true;
    private static int winW = 800, winH = 600;

    public static void main(String[] args) {
        // --- window / context (GL 3.3 core) ---
        GLFWErrorCallback.createPrint(System.err).set();
        if (!GLFW.glfwInit()) throw new IllegalStateException("GLFW init failed");
        GLFW.glfwDefaultWindowHints();
        GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MAJOR, 3);
        GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MINOR, 3);
        GLFW.glfwWindowHint(GLFW.GLFW_OPENGL_PROFILE, GLFW.GLFW_OPENGL_CORE_PROFILE);
        GLFW.glfwWindowHint(GLFW.GLFW_OPENGL_FORWARD_COMPAT, GLFW.GLFW_TRUE);
        GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE, GLFW.GLFW_TRUE);
        GLFW.glfwWindowHint(GLFW.GLFW_RESIZABLE, GLFW.GLFW_TRUE);

        long window = GLFW.glfwCreateWindow(winW, winH, "SBGPU: rects + scissor (press S)", MemoryUtil.NULL, MemoryUtil.NULL);
        if (window == MemoryUtil.NULL) { GLFW.glfwTerminate(); throw new RuntimeException("GLFW window failed"); }

        GLFW.glfwMakeContextCurrent(window);
        GL.createCapabilities();
        GLFW.glfwSwapInterval(1);

        // Handle resize
GLFW.glfwSetFramebufferSizeCallback(window, (long win, int width, int height) -> {
    winW = Math.max(1, width);
    winH = Math.max(1, height);
    GL11.glViewport(0, 0, winW, winH);
    GL20.glUseProgram(prog);
    GL20.glUniform2f(uScreenLoc, (float) winW, (float) winH);
});


        // Key toggle: S = scissor on/off, ESC closes
        GLFW.glfwSetKeyCallback(window, (win, key, scancode, action, mods) -> {
            if (action == GLFW.GLFW_PRESS) {
                if (key == GLFW.GLFW_KEY_ESCAPE) GLFW.glfwSetWindowShouldClose(win, true);
                if (key == GLFW.GLFW_KEY_S) scissorEnabled = !scissorEnabled;
            }
        });

        // initial viewport/uniform
        int[] fbw = new int[1], fbh = new int[1];
        GLFW.glfwGetFramebufferSize(window, fbw, fbh);
        winW = Math.max(1, fbw[0]); winH = Math.max(1, fbh[0]);
        GL11.glViewport(0, 0, winW, winH);

        // --- pipeline setup ---
        prog = createProgram(VS_SRC, FS_SRC);
        GL20.glUseProgram(prog);
        uScreenLoc = GL20.glGetUniformLocation(prog, "uScreen");
        GL20.glUniform2f(uScreenLoc, (float)winW, (float)winH);

        vao = GL30.glGenVertexArrays();
        GL30.glBindVertexArray(vao);

        vbo = GL15.glGenBuffers();
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, vbo);

        final int FLOATS_PER_VERT = 5; // x,y,r,g,b
        final int STRIDE = FLOATS_PER_VERT * Float.BYTES;

        // layout(location=0) vec2 aPos;
        GL20.glEnableVertexAttribArray(0);
        GL20.glVertexAttribPointer(0, 2, GL11.GL_FLOAT, false, STRIDE, 0L);

        // layout(location=1) vec3 aColor;
        GL20.glEnableVertexAttribArray(1);
        GL20.glVertexAttribPointer(1, 3, GL11.GL_FLOAT, false, STRIDE, 2L * Float.BYTES);

        DrawList dl = new DrawList();

        long start = System.nanoTime();
        while (!GLFW.glfwWindowShouldClose(window)) {
            double t = (System.nanoTime() - start) * 1e-9;

            GL11.glClearColor(0.10f, 0.14f, 0.22f, 1.0f);
            GL11.glClear(GL11.GL_COLOR_BUFFER_BIT);

            // animated scissor box (breathing)
            int scW = (int)(Math.round(200 + Math.sin(t*1.2) * 120));
            int scH = (int)(Math.round(160 + Math.cos(t*1.0) * 100));
            int scX = winW/2 - scW/2;
            int scY = winH/2 - scH/2;

            if (scissorEnabled) {
                GL11.glEnable(GL11.GL_SCISSOR_TEST);
                // glScissor uses lower-left origin in window coords
                GL11.glScissor(scX, winH - (scY + scH), scW, scH);
            } else {
                GL11.glDisable(GL11.GL_SCISSOR_TEST);
            }

            // build a few rects
            dl.beginFrame();
            int cx = (int)(Math.sin(t * 0.7) * 120 + winW/2);
            int cy = (int)(Math.cos(t * 0.9) * 90  + winH/2);

            dl.addRect(cx - 110, cy - 80, 220, 160, 0xFFFF3B30); // red
            dl.addRect(cx - 70,  cy - 40, 140,  80, 0xFF34C759); // green
            dl.addRect(40, 40, 120, 60, 0xFF0A84FF);             // blue
            dl.addRect(winW-160, winH-100, 120, 60, 0xFFFFD60A); // yellow
            dl.endFrame();

            replayRects(dl);

            // outline the scissor box so it’s visible
            if (scissorEnabled) {
                GL11.glDisable(GL11.GL_SCISSOR_TEST);
                // simple border by drawing four thin rects
                DrawList border = new DrawList();
                border.beginFrame();
                int c = 0xFFFFFFFF;
                border.addRect(scX, scY, scW, 2, c);
                border.addRect(scX, scY+scH-2, scW, 2, c);
                border.addRect(scX, scY, 2, scH, c);
                border.addRect(scX+scW-2, scY, 2, scH, c);
                border.endFrame();
                replayRects(border);
            }

            GLFW.glfwSwapBuffers(window);
            GLFW.glfwPollEvents();
        }

        // cleanup
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, 0);
        GL15.glDeleteBuffers(vbo);
        GL30.glBindVertexArray(0);
        GL30.glDeleteVertexArrays(vao);
        GL20.glUseProgram(0);
        GL20.glDeleteProgram(prog);

        GLFW.glfwDestroyWindow(window);
        GLFW.glfwTerminate();
        GLFW.glfwSetErrorCallback(null).free();
    }

    private static void replayRects(DrawList dl) {
        List<DrawList.Rect> rs = dl.rects();
        if (rs.isEmpty()) return;

        int vertCount = rs.size() * 6; // 2 triangles per rect
        FloatBuffer buf = MemoryUtil.memAllocFloat(vertCount * 5);

        for (DrawList.Rect r : rs) {
            float x0 = r.x, y0 = r.y, x1 = r.x + r.w, y1 = r.y + r.h;
            float[] rgb = argbToRgb(r.argb);

            putV(buf, x0, y0, rgb); putV(buf, x1, y0, rgb); putV(buf, x1, y1, rgb);
            putV(buf, x0, y0, rgb); putV(buf, x1, y1, rgb); putV(buf, x0, y1, rgb);
        }
        buf.flip();

        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, vbo);
        GL15.glBufferData(GL15.GL_ARRAY_BUFFER, buf, GL15.GL_DYNAMIC_DRAW);
        MemoryUtil.memFree(buf);

        GL11.glDrawArrays(GL11.GL_TRIANGLES, 0, vertCount);
    }

    private static void putV(FloatBuffer b, float x, float y, float[] rgb) {
        b.put(x).put(y).put(rgb[0]).put(rgb[1]).put(rgb[2]);
    }

    private static float[] argbToRgb(int argb) {
        return new float[] {
            ((argb >> 16) & 0xFF) / 255f,
            ((argb >>  8) & 0xFF) / 255f,
            ( argb        & 0xFF) / 255f
        };
    }

    // --- shaders ---
    private static final String VS_SRC =
        "#version 330 core\n" +
        "layout(location=0) in vec2 aPos;\n" +
        "layout(location=1) in vec3 aColor;\n" +
        "uniform vec2 uScreen;\n" +
        "out vec3 vColor;\n" +
        "void main(){\n" +
        "  vec2 ndc = vec2(aPos.x / uScreen.x, aPos.y / uScreen.y) * 2.0 - 1.0;\n" +
        "  ndc.y = -ndc.y;\n" +
        "  gl_Position = vec4(ndc, 0.0, 1.0);\n" +
        "  vColor = aColor;\n" +
        "}\n";

    private static final String FS_SRC =
        "#version 330 core\n" +
        "in vec3 vColor;\n" +
        "out vec4 fragColor;\n" +
        "void main(){ fragColor = vec4(vColor, 1.0); }\n";

    private static int createProgram(String vs, String fs){
        int v = compile(GL20.GL_VERTEX_SHADER, vs);
        int f = compile(GL20.GL_FRAGMENT_SHADER, fs);
        int p = GL20.glCreateProgram();
        GL20.glAttachShader(p, v);
        GL20.glAttachShader(p, f);
        GL20.glLinkProgram(p);
        if (GL20.glGetProgrami(p, GL20.GL_LINK_STATUS) == GL11.GL_FALSE) {
            throw new RuntimeException("Program link error: " + GL20.glGetProgramInfoLog(p));
        }
        GL20.glDeleteShader(v);
        GL20.glDeleteShader(f);
        return p;
    }

    private static int compile(int type, String src){
        int s = GL20.glCreateShader(type);
        GL20.glShaderSource(s, src);
        GL20.glCompileShader(s);
        if (GL20.glGetShaderi(s, GL20.GL_COMPILE_STATUS) == GL11.GL_FALSE) {
            throw new RuntimeException("Shader compile error: " + GL20.glGetShaderInfoLog(s));
        }
        return s;
    }
}
