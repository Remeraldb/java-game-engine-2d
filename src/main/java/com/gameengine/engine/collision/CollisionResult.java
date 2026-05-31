package com.gameengine.engine.collision;

import com.gameengine.engine.entity.GameObject;

/**
 * Holds the result of a collision check between two objects.
 * If colliding, also carries penetration depth so the resolver can push objects apart.
 */
public record CollisionResult(
        GameObject a,
        GameObject b,
        boolean colliding,
        double overlapX,
        double overlapY
) {
    public static CollisionResult none(GameObject a, GameObject b) {
        return new CollisionResult(a, b, false, 0, 0);
    }
}
