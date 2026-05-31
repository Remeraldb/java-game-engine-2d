package com.gameengine.engine.entity;

import com.gameengine.engine.component.PhysicsComponent;
import com.gameengine.engine.component.RenderComponent;
import com.gameengine.engine.component.TransformComponent;
import com.gameengine.engine.physics.Vector2D;
import javafx.scene.paint.Color;

/**
 * Factory pattern: centralizes object creation so callers don't need to
 * know internal wiring of components.
 */
public class GameObjectFactory {

    /**
     * Creates a dynamic object affected by physics (e.g. a player or box).
     */
    public static GameObject createDynamic(String name, double x, double y,
                                           double width, double height,
                                           double mass, Color color) {
        TransformComponent transform = new TransformComponent(new Vector2D(x, y), width, height);
        PhysicsComponent physics = new PhysicsComponent(mass, false);
        RenderComponent render = new RenderComponent(color);
        return new GameObject(name, transform, physics, render);
    }

    /**
     * Creates a static object that never moves (e.g. ground or platform).
     */
    public static GameObject createStatic(String name, double x, double y,
                                          double width, double height, Color color) {
        TransformComponent transform = new TransformComponent(new Vector2D(x, y), width, height);
        PhysicsComponent physics = new PhysicsComponent(Double.MAX_VALUE, true);
        RenderComponent render = new RenderComponent(color);
        return new GameObject(name, transform, physics, render);
    }
}
