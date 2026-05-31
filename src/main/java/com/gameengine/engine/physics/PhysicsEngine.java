package com.gameengine.engine.physics;

import com.gameengine.engine.collision.AabbCollisionDetector;
import com.gameengine.engine.collision.CollisionResolver;
import com.gameengine.engine.collision.CollisionResult;
import com.gameengine.engine.component.PhysicsComponent;
import com.gameengine.engine.component.TransformComponent;
import com.gameengine.engine.entity.GameObject;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * The physics engine processes one simulation tick (deltaTime seconds).
 *
 * Each tick:
 * 1. Apply gravity to dynamic objects
 * 2. Integrate forces → update velocities
 * 3. Move objects by their velocity
 * 4. Detect and resolve all pairwise collisions
 * 5. Remove objects that fell off-screen (cleaned up by the caller)
 */
@Component
public class PhysicsEngine {

    public static final double GRAVITY = 980.0; // pixels/s² — snappier feel
    private static final double FRICTION = 0.82; // horizontal velocity damping on ground contact
    private static final double BOUNCE    = 0.18; // small bounce on vertical collision

    private final AabbCollisionDetector detector;
    private final CollisionResolver resolver;

    public PhysicsEngine(AabbCollisionDetector detector, CollisionResolver resolver) {
        this.detector = detector;
        this.resolver = resolver;
    }

    public void update(List<GameObject> objects, double deltaTime) {
        for (GameObject obj : objects) {
            PhysicsComponent physics = obj.getPhysics();
            if (physics.isStatic()) continue;

            physics.applyForce(new Vector2D(0, GRAVITY * physics.getMass()));
            physics.integrate(deltaTime);

            TransformComponent transform = obj.getTransform();
            Vector2D newPos = transform.getPosition().add(physics.getVelocity().scale(deltaTime));
            transform.setPosition(newPos);
        }

        // Resolve all pairwise collisions; apply slight bounce and friction
        for (int i = 0; i < objects.size(); i++) {
            for (int j = i + 1; j < objects.size(); j++) {
                CollisionResult result = detector.detect(objects.get(i), objects.get(j));
                if (result.colliding()) {
                    resolver.resolve(result);
                    applyBounceAndFriction(result);
                }
            }
        }
    }

    /**
     * After positional resolution, apply a tiny bounce on the collision axis
     * and friction on the perpendicular axis so stacking looks natural.
     */
    private void applyBounceAndFriction(CollisionResult result) {
        PhysicsComponent pa = result.a().getPhysics();
        PhysicsComponent pb = result.b().getPhysics();

        // Vertical collision (overlapY < overlapX means we resolved on Y axis)
        if (result.overlapY() < result.overlapX()) {
            if (!pa.isStatic()) {
                double vy = -pa.getVelocity().y() * BOUNCE;
                double vx = pa.getVelocity().x() * FRICTION;
                pa.setVelocity(new Vector2D(vx, vy));
            }
            if (!pb.isStatic()) {
                double vy = -pb.getVelocity().y() * BOUNCE;
                double vx = pb.getVelocity().x() * FRICTION;
                pb.setVelocity(new Vector2D(vx, vy));
            }
        } else {
            // Horizontal collision — kill horizontal velocity
            if (!pa.isStatic()) pa.setVelocity(new Vector2D(0, pa.getVelocity().y()));
            if (!pb.isStatic()) pb.setVelocity(new Vector2D(0, pb.getVelocity().y()));
        }
    }
}
