package com.gameengine.engine.collision;

import com.gameengine.engine.entity.GameObject;

/**
 * Interface for collision detection strategies.
 * Interface Segregation: detection logic is decoupled from resolution logic.
 * Swap implementations (AABB, circle, SAT) without changing the rest of the engine.
 */
public interface CollisionDetector {
    CollisionResult detect(GameObject a, GameObject b);
}
