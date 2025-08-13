package com.daddyzilla.rig;

public final class TestRig {
    private static RigWindow win; // keep a strong ref

    public static void main(String[] args) {
        Rig.init();

        RigWindow.Desc d = new RigWindow.Desc();
        d.title = "SBEngine (Rig)";
        win = new RigWindow(d, new RigCallbacks() {
            @Override public void onKey(int t,int kc,int m,long n){ System.out.println("key "+t+" "+kc); }
            @Override public void onMouse(int t,int x,int y,int b,int wh,int m,long n){ }
            @Override public void onResize(int w,int h){ System.out.println("resize "+w+"x"+h); }
        });

        // “Use” the variable so the warning disappears
        win.setTitle("SBEngine (Rig) — " + win.width() + "x" + win.height());

        System.out.println("Rig initialized. Ctrl+C to quit.");
        while (true) { 
            Rig.poll();
            try { Thread.sleep(16);} catch (InterruptedException ignored) {}
        }
    }
}
