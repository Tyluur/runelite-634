package net.runelite.client.plugins.voiddebug;

import net.runelite.api.Client;
import net.runelite.client.ui.overlay.Overlay;
import javax.inject.Inject;
import java.awt.*;

public class VoidDebugOverlay extends Overlay {
    private final Client client;

    @Inject
    public VoidDebugOverlay(Client client) {
        this.client = client;
        // Don't set position/layer – we'll draw manually
    }

    @Override
    public Dimension render(Graphics2D g) {
        // This won't be called by OverlayManager – we'll call it manually
        return null;
    }

    // Add this method to draw directly
    public void paintDirect(Graphics2D g) {
        System.out.println("PAINT DIRECT tick=" + client.getTickCount()); // Should spam now

        g.setColor(new Color(0, 0, 0, 180));
        g.fillRect(5, 5, 150, 80);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 12));
        g.drawString("State: " + client.getGameState().name(), 10, 20);
        g.drawString("Plane: " + client.getPlane(), 10, 35);
        g.drawString("Base: " + client.getBaseX() + "," + client.getBaseY(), 10, 50);
        g.drawString("Tick: " + client.getTickCount(), 10, 65);
    }
}