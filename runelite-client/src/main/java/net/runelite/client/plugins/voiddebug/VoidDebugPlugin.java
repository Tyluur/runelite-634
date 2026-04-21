package net.runelite.client.plugins.voiddebug;

import com.google.inject.Provides;
import net.runelite.api.Client;
import net.runelite.client.Client634Adapter;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;

import javax.inject.Inject;
import javax.swing.*;
import java.awt.*;

@PluginDescriptor(name = "634 Debug", description = "Shows 634 internals", tags = {"634", "debug"})
public class VoidDebugPlugin extends Plugin {
    @Inject private Client client;
    @Inject private OverlayManager overlayManager;
    @Inject private VoidDebugOverlay overlay;

    private JWindow overlayWindow;
    private Timer timer;

    @Override
    protected void startUp() {
        overlayManager.add(overlay);

        Component game = (Component) ((Client634Adapter)client).getClient();

        // Create undecorated transparent window over game
        overlayWindow = new JWindow(SwingUtilities.getWindowAncestor(game));
        overlayWindow.setBackground(new Color(0, 0, 0, 0));
        overlayWindow.setAlwaysOnTop(true);

        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                g2.setColor(new Color(0, 0, 0, 180));
                g2.fillRect(0, 0, 160, 90);

                g2.setColor(Color.GREEN);
                g2.setFont(new Font("Monospaced", Font.BOLD, 12));
                g2.drawString("State: " + client.getGameState(), 5, 15);
                g2.drawString("Tick: " + client.getTickCount(), 5, 30);
                g2.drawString("Plane: " + client.getPlane(), 5, 45);
                g2.drawString("Base: " + client.getBaseX() + "," + client.getBaseY(), 5, 60);
                g2.drawString("FPS: " + client.getFPS(), 5, 75);
            }
        };
        panel.setOpaque(false);
        overlayWindow.add(panel);
        overlayWindow.setSize(160, 90);

        timer = new Timer(50, e -> {
            Window window = SwingUtilities.getWindowAncestor(game);
            boolean visible = game.isShowing() &&
                    window != null &&
                    window.isVisible() &&
                    (!(window instanceof Frame) || (((Frame) window).getExtendedState() & Frame.ICONIFIED) == 0);

            if (visible) {
                try {
                    Point loc = game.getLocationOnScreen();
                    overlayWindow.setLocation(loc.x + 5, loc.y + 5);
                    overlayWindow.setVisible(true);
                    panel.repaint();
                } catch (IllegalComponentStateException ignored) {
                    // Window not on screen yet
                    overlayWindow.setVisible(false);
                }
            } else {
                overlayWindow.setVisible(false);
            }
        });
        timer.start();
    }

    @Override
    protected void shutDown() {
        overlayManager.remove(overlay);
        if (timer != null) timer.stop();
        if (overlayWindow != null) {
            overlayWindow.setVisible(false);
            overlayWindow.dispose();
        }
    }

    @Provides
    VoidDebugConfig provideConfig(ConfigManager cm) {
        return cm.getConfig(VoidDebugConfig.class);
    }
}