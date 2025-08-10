package com.daddyzilla.sbengine.modules.viewport;

import com.daddyzilla.sbengine.modules.viewport.vpcore.VPConfig;
import com.daddyzilla.sbengine.modules.viewport.vpcore.VPManager;
import com.daddyzilla.sbengine.modules.viewport.vpui.viewportshell.VPEditorFrame;
import com.daddyzilla.sbengine.modules.viewport.vpui.vpsplash.SplashScreen;

import javax.swing.*;

public class ViewPortEditor {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Initialize everything first
            VPConfig config = new VPConfig(1024, 768, false);
            VPManager manager = new VPManager(config);
            VPEditorFrame frame = new VPEditorFrame(manager);

            // Force it to front
            frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
            frame.setVisible(true);
            frame.toFront();
            frame.requestFocus();

            // Splash layer on top
            SplashScreen splash = new SplashScreen(
                "src/main/java/com/daddyzilla/sbengine/sbcore/images/logo/splash/VPSplash.png"
            );
            splash.showSplash(4000);

            // Launch main runtime
            new Thread(manager::launch).start();
        });
    }
}
