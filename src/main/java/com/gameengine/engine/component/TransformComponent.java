package com.gameengine.engine.component;

import com.gameengine.engine.physics.Vector2D;

/**
 * Stores position and dimensions of a game object in world space.
 */
public class TransformComponent {

    private Vector2D position;
    private final double width;
    private final double height;

    public TransformComponent(Vector2D position, double width, double height) {
        this.position = position;
        this.width = width;
        this.height = height;
    }

    public Vector2D getPosition() { return position; }
    public void setPosition(Vector2D position) { this.position = position; }
    public double getWidth() { return width; }
    public double getHeight() { return height; }

    /** Returns the right edge X coordinate. */
    public double getMaxX() { return position.x() + width; }

    /** Returns the bottom edge Y coordinate (Y increases downward). */
    public double getMaxY() { return position.y() + height; }
}
