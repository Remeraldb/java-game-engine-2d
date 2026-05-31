package com.gameengine.engine.collision;

import com.gameengine.engine.component.TransformComponent;
import com.gameengine.engine.entity.GameObject;
import org.springframework.stereotype.Component;

/**
 * AABB (Axis-Aligned Bounding Box) collision detection.
 * Two rectangles overlap if they overlap on both the X and Y axes.
 * Returns overlap depths so the resolver knows how much to separate the objects.
 */
@Component
public class AabbCollisionDetector implements CollisionDetector {

    @Override
    public CollisionResult detect(GameObject a, GameObject b) {
        TransformComponent ta = a.getTransform();
        TransformComponent tb = b.getTransform();

        // Distance between centers on each axis
        double ax = ta.getPosition().x() + ta.getWidth() / 2;
        double ay = ta.getPosition().y() + ta.getHeight() / 2;
        double bx = tb.getPosition().x() + tb.getWidth() / 2;
        double by = tb.getPosition().y() + tb.getHeight() / 2;

        double overlapX = (ta.getWidth() / 2 + tb.getWidth() / 2) - Math.abs(ax - bx);
        double overlapY = (ta.getHeight() / 2 + tb.getHeight() / 2) - Math.abs(ay - by);

        if (overlapX > 0 && overlapY > 0) {
            return new CollisionResult(a, b, true, overlapX, overlapY);
        }
        return CollisionResult.none(a, b);
    }
}
