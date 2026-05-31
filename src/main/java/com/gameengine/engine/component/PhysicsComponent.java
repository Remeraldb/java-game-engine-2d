package com.gameengine.engine.component;

import com.gameengine.engine.physics.Vector2D;

/**
 * Stores all physics-related state for a game object:
 * velocity, accumulated forces, mass, and whether physics applies at all.
 *
 * Follows Single Responsibility: only physics data, no rendering or game logic.
 */
public class PhysicsComponent {

    private Vector2D velocity;
    private Vector2D accumulatedForce;
    private final double mass;
    private final boolean isStatic; // static objects don't move (e.g. platforms)

    public PhysicsComponent(double mass, boolean isStatic) {
        this.mass = mass;
        this.isStatic = isStatic;
        this.velocity = Vector2D.ZERO;
        this.accumulatedForce = Vector2D.ZERO;
    }

    /** Apply a force that will be resolved on the next physics step. */
    public void applyForce(Vector2D force) {
        if (!isStatic) {
            accumulatedForce = accumulatedForce.add(force);
        }
    }

    /** Integrate forces into velocity and clear the accumulator. */
    public void integrate(double deltaTime) {
        if (isStatic) return;

        // F = ma → a = F/m
        Vector2D acceleration = accumulatedForce.scale(1.0 / mass);
        velocity = velocity.add(acceleration.scale(deltaTime));
        accumulatedForce = Vector2D.ZERO;
    }

    public Vector2D getVelocity() { return velocity; }
    public void setVelocity(Vector2D velocity) { this.velocity = velocity; }
    public double getMass() { return mass; }
    public boolean isStatic() { return isStatic; }
}
