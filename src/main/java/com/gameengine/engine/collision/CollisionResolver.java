package com.gameengine.engine.collision;

import com.gameengine.engine.component.PhysicsComponent;
import com.gameengine.engine.component.TransformComponent;
import com.gameengine.engine.physics.Vector2D;
import org.springframework.stereotype.Component;

/**
 * Resolves a detected collision by:
 * 1. Separating objects along the axis of minimum penetration
 * 2. Zeroing out velocity on that axis to prevent sinking
 */
@Component
public class CollisionResolver {

    public void resolve(CollisionResult result) {
        if (!result.colliding()) return;

        TransformComponent ta = result.a().getTransform();
        TransformComponent tb = result.b().getTransform();
        PhysicsComponent pa = result.a().getPhysics();
        PhysicsComponent pb = result.b().getPhysics();

        // Resolve along the axis with the smaller overlap (minimum separation vector)
        if (result.overlapY() < result.overlapX()) {
            resolveVertical(ta, tb, pa, pb, result.overlapY());
        } else {
            resolveHorizontal(ta, tb, pa, pb, result.overlapX());
        }
    }

    private void resolveVertical(TransformComponent ta, TransformComponent tb,
                                  PhysicsComponent pa, PhysicsComponent pb, double overlap) {
        // Determine which object is above the other
        boolean aIsAbove = ta.getPosition().y() < tb.getPosition().y();

        if (!pa.isStatic() && !pb.isStatic()) {
            double half = overlap / 2;
            ta.setPosition(new Vector2D(ta.getPosition().x(),
                    ta.getPosition().y() + (aIsAbove ? -half : half)));
            tb.setPosition(new Vector2D(tb.getPosition().x(),
                    tb.getPosition().y() + (aIsAbove ? half : -half)));
            pa.setVelocity(new Vector2D(pa.getVelocity().x(), 0));
            pb.setVelocity(new Vector2D(pb.getVelocity().x(), 0));
        } else if (!pa.isStatic()) {
            ta.setPosition(new Vector2D(ta.getPosition().x(),
                    ta.getPosition().y() + (aIsAbove ? -overlap : overlap)));
            pa.setVelocity(new Vector2D(pa.getVelocity().x(), 0));
        } else if (!pb.isStatic()) {
            tb.setPosition(new Vector2D(tb.getPosition().x(),
                    tb.getPosition().y() + (aIsAbove ? overlap : -overlap)));
            pb.setVelocity(new Vector2D(pb.getVelocity().x(), 0));
        }
    }

    private void resolveHorizontal(TransformComponent ta, TransformComponent tb,
                                    PhysicsComponent pa, PhysicsComponent pb, double overlap) {
        boolean aIsLeft = ta.getPosition().x() < tb.getPosition().x();

        if (!pa.isStatic() && !pb.isStatic()) {
            double half = overlap / 2;
            ta.setPosition(new Vector2D(ta.getPosition().x() + (aIsLeft ? -half : half),
                    ta.getPosition().y()));
            tb.setPosition(new Vector2D(tb.getPosition().x() + (aIsLeft ? half : -half),
                    tb.getPosition().y()));
            pa.setVelocity(new Vector2D(0, pa.getVelocity().y()));
            pb.setVelocity(new Vector2D(0, pb.getVelocity().y()));
        } else if (!pa.isStatic()) {
            ta.setPosition(new Vector2D(ta.getPosition().x() + (aIsLeft ? -overlap : overlap),
                    ta.getPosition().y()));
            pa.setVelocity(new Vector2D(0, pa.getVelocity().y()));
        } else if (!pb.isStatic()) {
            tb.setPosition(new Vector2D(tb.getPosition().x() + (aIsLeft ? overlap : -overlap),
                    tb.getPosition().y()));
            pb.setVelocity(new Vector2D(0, pb.getVelocity().y()));
        }
    }
}
