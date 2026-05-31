package com.gameengine.engine.entity;

import com.gameengine.engine.component.PhysicsComponent;
import com.gameengine.engine.component.RenderComponent;
import com.gameengine.engine.component.TransformComponent;

/**
 * A game object is a named container of components.
 * Uses the Entity-Component pattern: behavior is data driven, not inheritance driven.
 *
 * Each object has exactly three components for this engine:
 * - TransformComponent: position and size
 * - PhysicsComponent:   velocity, mass, forces
 * - RenderComponent:    color for drawing
 */
public class GameObject {

    private final String name;
    private final TransformComponent transform;
    private final PhysicsComponent physics;
    private final RenderComponent render;

    public GameObject(String name, TransformComponent transform,
                      PhysicsComponent physics, RenderComponent render) {
        this.name = name;
        this.transform = transform;
        this.physics = physics;
        this.render = render;
    }

    public String getName() { return name; }
    public TransformComponent getTransform() { return transform; }
    public PhysicsComponent getPhysics() { return physics; }
    public RenderComponent getRender() { return render; }
}
