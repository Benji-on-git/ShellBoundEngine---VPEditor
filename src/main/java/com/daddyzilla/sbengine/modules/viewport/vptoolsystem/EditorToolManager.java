package com.daddyzilla.sbengine.modules.viewport.vptoolsystem;

import java.awt.event.MouseEvent;
import java.util.*;
import java.util.function.Consumer;

import com.daddyzilla.sbengine.sbcore.sbrenderingutils.sbgraphics.SBGraphics2D;

/**
 * Oversees all editor tools and provides a lightweight command-based
 * undo/redo stack. (AWT-free overlay rendering)
 */
public class EditorToolManager {

    /* ------------------------------------------------------------------ */
    /* TOOL REGISTRY                                                      */
    /* ------------------------------------------------------------------ */
    private final Map<String, EditorTool> tools = new HashMap<>();
    private EditorTool activeTool = null;

    /** Listener for active tool changes (for things like VPDirtyRectsController). */
    public interface ActiveToolListener {
        void onActiveToolChanged(EditorTool newTool, EditorTool oldTool);
    }
    private final List<ActiveToolListener> activeToolListeners = new ArrayList<>();

    public void register(EditorTool t){
        if (t != null) tools.put(t.getName(), t);
    }

    public void activate(String name){
        EditorTool next = tools.get(name);
        if (next == activeTool) return;

        EditorTool prev = activeTool;
        if (activeTool != null) activeTool.deactivate();
        activeTool = next;
        if (activeTool != null) activeTool.activate();

        // Notify listeners AFTER the new tool has been activated.
        fireActiveToolChanged(activeTool, prev);
    }

    /** Optional convenience if you already have the instance. */
    public void activate(EditorTool tool){
        if (tool == null) {
            activate((String) null);
            return;
        }
        activate(tool.getName());
    }

    public EditorTool getActiveTool(){ return activeTool; }

    /** Subscribe to active tool change events. */
    public void addActiveToolListener(ActiveToolListener l){
        if (l != null) activeToolListeners.add(l);
    }
    public void removeActiveToolListener(ActiveToolListener l){
        activeToolListeners.remove(l);
    }

    /** Convenience overload if you just want a Consumer. */
    public void addActiveToolListener(Consumer<EditorTool> onNewTool){
        if (onNewTool != null) {
            activeToolListeners.add((newTool, _ ) -> onNewTool.accept(newTool));
        }
    }

    private void fireActiveToolChanged(EditorTool newTool, EditorTool oldTool){
        if (activeToolListeners.isEmpty()) return;
        List<ActiveToolListener> snapshot = new ArrayList<>(activeToolListeners);
        for (ActiveToolListener l : snapshot) {
            try { l.onActiveToolChanged(newTool, oldTool); }
            catch (Exception ignored) {}
        }
    }

    /* ------------------------------------------------------------------ */
    /* COMMAND STACK (undo/redo)                                          */
    /* ------------------------------------------------------------------ */
    public interface EditorCommand{
        void undo();
        void redo();
    }

    private final Deque<EditorCommand> undoStack = new ArrayDeque<>();
    private final Deque<EditorCommand> redoStack = new ArrayDeque<>();
    private       int  historyLimit = 100;

    /** Push after performing an operation */
    public void pushCommand(EditorCommand cmd){
        undoStack.push(cmd);
        redoStack.clear();
        if (undoStack.size() > historyLimit) undoStack.removeLast();
    }

    public void undo(){
        if (undoStack.isEmpty()) return;
        EditorCommand cmd = undoStack.pop();
        cmd.undo();
        redoStack.push(cmd);
    }
    public void redo(){
        if (redoStack.isEmpty()) return;
        EditorCommand cmd = redoStack.pop();
        cmd.redo();
        undoStack.push(cmd);
    }
    public void setHistoryLimit(int max){ historyLimit = Math.max(1,max); }

    /* ------------------------------------------------------------------ */
    /* TOOL ROUTING                                                       */
    /* ------------------------------------------------------------------ */
    public void renderOverlay(SBGraphics2D g){
        if (activeTool != null) activeTool.renderOverlay(g);
    }

    public void onMousePressed (MouseEvent e){ if (activeTool != null) activeTool.onMousePressed(e); }
    public void onMouseReleased(MouseEvent e){ if (activeTool != null) activeTool.onMouseReleased(e); }
    public void onMouseMoved   (MouseEvent e){ if (activeTool != null) activeTool.onMouseMoved(e);    }
    public void onMouseDragged (MouseEvent e){ if (activeTool != null) activeTool.onMouseDragged(e);  }

    /* ------------------------------------------------------------------ */
    /* HOUSEKEEPING                                                       */
    /* ------------------------------------------------------------------ */
    public void clearTools(){
        tools.clear();
        EditorTool prev = activeTool;
        activeTool = null;
        fireActiveToolChanged(null, prev);
    }
}
