package com.daddyzilla.sbengine.modules.viewport.vptoolsystem;

import java.util.*;
import java.util.function.Consumer;

import com.daddyzilla.sbengine.sbcore.services.sbinput.inputmanagers.InputManager;
import com.daddyzilla.sbengine.sbcore.services.sbrenderingutils.sbgraphics.graphics2d.SBGraphics2D;

public class EditorToolManager {

    /* ------------------------- Tool registry ------------------------- */
    private final Map<String, EditorTool> tools = new HashMap<>();
    private EditorTool activeTool = null;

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

        fireActiveToolChanged(activeTool, prev);
    }

    public void activate(EditorTool tool){
        activate(tool == null ? null : tool.getName());
    }

    public EditorTool getActiveTool(){ return activeTool; }

    /** For HUDs/overlays */
    public String getActiveToolName() {
        return (activeTool != null) ? activeTool.getName() : null;
    }

    public boolean isActive(String name) {
        String n = getActiveToolName();
        return n != null && n.equalsIgnoreCase(String.valueOf(name));
    }

    public void addActiveToolListener(ActiveToolListener l){
        if (l != null) activeToolListeners.add(l);
    }
    public void removeActiveToolListener(ActiveToolListener l){
        activeToolListeners.remove(l);
    }
  
    public void addActiveToolListener(Consumer<EditorTool> onNewTool){
        if (onNewTool == null) return;
        activeToolListeners.add(new ActiveToolListener() {
       
    @Override
    public void onActiveToolChanged(EditorTool newTool, EditorTool oldTool)
        { onNewTool.accept(newTool); } });
    }

    private void fireActiveToolChanged(EditorTool newTool, EditorTool oldTool){
        if (activeToolListeners.isEmpty()) return;
        List<ActiveToolListener> snap = new ArrayList<>(activeToolListeners);
        for (ActiveToolListener l : snap) {
            try { l.onActiveToolChanged(newTool, oldTool); } catch (Exception ignored) {}
        }
    }

    /* --------------------- Undo / Redo command stack --------------------- */
    public interface EditorCommand { void undo(); void redo(); }

    private final Deque<EditorCommand> undoStack = new ArrayDeque<>();
    private final Deque<EditorCommand> redoStack = new ArrayDeque<>();
    private int historyLimit = 100;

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
    public void setHistoryLimit(int max){ historyLimit = Math.max(1, max); }

    /* --------------------------- Routing --------------------------- */
    public void renderOverlay(SBGraphics2D g){
        if (activeTool != null) activeTool.renderOverlay(g);
    }

    // New input path (sbcore)
    public void onKey(InputManager input){
        if (activeTool != null) activeTool.onKey(input);
    }

    public void onMousePressed (InputManager input){ if (activeTool != null) activeTool.onMousePressed(input); }
    public void onMouseReleased(InputManager input){ if (activeTool != null) activeTool.onMouseReleased(input); }
    public void onMouseMoved   (InputManager input){ if (activeTool != null) activeTool.onMouseMoved(input); }
    public void onMouseDragged (InputManager input){ if (activeTool != null) activeTool.onMouseDragged(input); }

    /** Optional per-frame update pass-through for continuous behavior. */
    public void update(InputManager input, float dtSeconds){
        if (activeTool != null) activeTool.update(input, dtSeconds);
    }

    /* ------------------------- Housekeeping ------------------------- */
    public void clearTools(){
        tools.clear();
        EditorTool prev = activeTool;
        activeTool = null;
        fireActiveToolChanged(null, prev);
    }
}
