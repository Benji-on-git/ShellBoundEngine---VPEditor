package com.daddyzilla.sbengine.modules.viewport.vpui.vpsplash;

import javax.swing.*;
import java.awt.*;

public class SplashScreen extends JWindow {

    private final float fadeStep = 0.05f;
    private final int fadeDelay = 40;
    private final Image scaledImage;

    public SplashScreen(String imagePath) {
        // Get screen size
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();

        // Load and scale image to screen dimensions
        ImageIcon icon = new ImageIcon(imagePath);
        Image original = icon.getImage();
        this.scaledImage = original.getScaledInstance(
                screenSize.width, screenSize.height, Image.SCALE_SMOOTH
        );

        // Create custom panel to paint stretched image
        JPanel imagePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(scaledImage, 0, 0, getWidth(), getHeight(), this);
            }
        };
        imagePanel.setPreferredSize(screenSize);

        getContentPane().add(imagePanel);
        pack();

        setLocationRelativeTo(null);
        setAlwaysOnTop(true);
    }

    public void showSplash(int visibleDurationMillis) {
        setVisible(true);

        // Fade out after delay
        new Timer(visibleDurationMillis, __unused -> fadeOut()).start();
    }

    private void fadeOut() {
        new Thread(() -> {
            float opacity = 1.0f;

            while (opacity >= 0f) {
                final float currentOpacity = opacity;

                SwingUtilities.invokeLater(() -> {
                    setOpacity(currentOpacity);
                });

                try {
                    Thread.sleep(fadeDelay);
                } catch (InterruptedException ignored) {}

                opacity -= fadeStep;
            }

            SwingUtilities.invokeLater(() -> {
                setVisible(false);
                dispose();
            });
        }).start();
    }
}

