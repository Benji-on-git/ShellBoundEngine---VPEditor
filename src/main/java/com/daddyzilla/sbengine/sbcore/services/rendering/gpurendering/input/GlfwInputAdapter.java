package com.daddyzilla.sbengine.sbcore.services.rendering.gpurendering.input;

import org.lwjgl.glfw.*;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

/** Minimal GLFW input adapter: installs callbacks and buffers events. */
public final class GlfwInputAdapter {

    public sealed interface Event permits Key, Char, MouseButton, MouseMove, Scroll, Focus {
        long timeNanos();
    }

    public record Key(long timeNanos, int key, int scancode, int action, int mods) implements Event {}
    public record Char(long timeNanos, int codepoint) implements Event {}
    public record MouseButton(long timeNanos, int button, int action, int mods) implements Event {}
    public record MouseMove(long timeNanos, double x, double y) implements Event {}
    public record Scroll(long timeNanos, double dx, double dy) implements Event {}
    public record Focus(long timeNanos, boolean focused) implements Event {}

    private final ArrayDeque<Event> queue = new ArrayDeque<>();

    private GLFWKeyCallbackI keyCB;
    private GLFWCharCallbackI charCB;
    private GLFWMouseButtonCallbackI mouseCB;
    private GLFWCursorPosCallbackI cursorCB;
    private GLFWScrollCallbackI scrollCB;
    private GLFWWindowFocusCallbackI focusCB;

    public GlfwInputAdapter(long window) {
        install(window);
    }

    private void install(long window) {
        keyCB = (w, key, sc, action, mods) ->
            enqueue(new Key(System.nanoTime(), key, sc, action, mods));
        charCB = (w, codepoint) ->
            enqueue(new Char(System.nanoTime(), codepoint));
        mouseCB = (w, btn, action, mods) ->
            enqueue(new MouseButton(System.nanoTime(), btn, action, mods));
        cursorCB = (w, x, y) ->
            enqueue(new MouseMove(System.nanoTime(), x, y));
        scrollCB = (w, dx, dy) ->
            enqueue(new Scroll(System.nanoTime(), dx, dy));
        focusCB = (w, focused) ->
            enqueue(new Focus(System.nanoTime(), focused));

        GLFW.glfwSetKeyCallback(window, keyCB);
        GLFW.glfwSetCharCallback(window, charCB);
        GLFW.glfwSetMouseButtonCallback(window, mouseCB);
        GLFW.glfwSetCursorPosCallback(window, cursorCB);
        GLFW.glfwSetScrollCallback(window, scrollCB);
        GLFW.glfwSetWindowFocusCallback(window, focusCB);
    }

    private void enqueue(Event e) {
        synchronized (queue) { queue.addLast(e); }
    }

    /** Drain and return a snapshot of all pending events. */
    public List<Event> poll() {
        ArrayList<Event> out = new ArrayList<>();
        synchronized (queue) {
            while (!queue.isEmpty()) out.add(queue.removeFirst());
        }
        return out;
    }

    /** Remove callbacks (call before window destruction if desired). */
    public void detach(long window) {
        GLFW.glfwSetKeyCallback(window, null);
        GLFW.glfwSetCharCallback(window, null);
        GLFW.glfwSetMouseButtonCallback(window, null);
        GLFW.glfwSetCursorPosCallback(window, null);
        GLFW.glfwSetScrollCallback(window, null);
        GLFW.glfwSetWindowFocusCallback(window, null);
    }
}
