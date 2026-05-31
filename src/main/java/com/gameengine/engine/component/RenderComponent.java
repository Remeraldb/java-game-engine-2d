package com.gameengine.engine.component;

import javafx.scene.paint.Color;

/**
 * Holds rendering information for a game object.
 * Separated from physics so rendering can be swapped independently (Open/Closed principle).
 */
public class RenderComponent {

    private Color color;
    private boolean visible;

    public RenderComponent(Color color) {
        this.color = color;
        this.visible = true;
    }

    public Color getColor() { return color; }
    public void setColor(Color color) { this.color = color; }
    public boolean isVisible() { return visible; }
    public void setVisible(boolean visible) { this.visible = visible; }

    /** Convert JavaFX Color to a hex string for persistence. */
    public String toHex() {
        return String.format("#%02X%02X%02X",
                (int) (color.getRed() * 255),
                (int) (color.getGreen() * 255),
                (int) (color.getBlue() * 255));
    }

    public static RenderComponent fromHex(String hex) {
        return new RenderComponent(Color.web(hex));
    }
}
