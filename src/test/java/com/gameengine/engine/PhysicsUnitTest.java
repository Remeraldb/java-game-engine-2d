package com.gameengine.engine;

import com.gameengine.engine.collision.AabbCollisionDetector;
import com.gameengine.engine.collision.CollisionResult;
import com.gameengine.engine.entity.GameObject;
import com.gameengine.engine.entity.GameObjectFactory;
import com.gameengine.engine.physics.Vector2D;
import javafx.scene.paint.Color;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

/**
 * Unit tests for physics math and AABB collision detection.
 * No Spring context needed — pure logic.
 */
class PhysicsUnitTest {

    private AabbCollisionDetector detector;

    @BeforeEach
    void setUp() {
        detector = new AabbCollisionDetector();
    }

    @Test
    void overlappingBoxesAreDetectedAsColliding() {
        GameObject a = GameObjectFactory.createDynamic("A", 0, 0, 50, 50, 1, Color.RED);
        GameObject b = GameObjectFactory.createDynamic("B", 30, 30, 50, 50, 1, Color.BLUE);

        assertThat(detector.detect(a, b).colliding()).isTrue();
    }

    @Test
    void separatedBoxesAreNotColliding() {
        GameObject a = GameObjectFactory.createDynamic("A", 0, 0, 40, 40, 1, Color.RED);
        GameObject b = GameObjectFactory.createDynamic("B", 200, 200, 40, 40, 1, Color.BLUE);

        assertThat(detector.detect(a, b).colliding()).isFalse();
    }

    @Test
    void touchingEdgesAreNotColliding() {
        // a ends at x=50, b starts at x=50 — adjacent but not overlapping
        GameObject a = GameObjectFactory.createDynamic("A", 0, 0, 50, 50, 1, Color.RED);
        GameObject b = GameObjectFactory.createDynamic("B", 50, 0, 50, 50, 1, Color.BLUE);

        assertThat(detector.detect(a, b).colliding()).isFalse();
    }

    @Test
    void collisionResultCarriesCorrectOverlapDepths() {
        // 10px overlap on both axes
        GameObject a = GameObjectFactory.createDynamic("A", 0, 0, 50, 50, 1, Color.RED);
        GameObject b = GameObjectFactory.createDynamic("B", 40, 40, 50, 50, 1, Color.BLUE);

        CollisionResult result = detector.detect(a, b);
        assertThat(result.colliding()).isTrue();
        assertThat(result.overlapX()).isCloseTo(10.0, within(0.001));
        assertThat(result.overlapY()).isCloseTo(10.0, within(0.001));
    }

    @Test
    void vector2DAdditionIsCorrect() {
        Vector2D sum = new Vector2D(3, 4).add(new Vector2D(1, -2));
        assertThat(sum.x()).isEqualTo(4.0);
        assertThat(sum.y()).isEqualTo(2.0);
    }

    @Test
    void vector2DLengthIsCorrect() {
        assertThat(new Vector2D(3, 4).length()).isEqualTo(5.0);
    }

    @Test
    void vector2DScaleIsCorrect() {
        Vector2D v = new Vector2D(2, -3).scale(3);
        assertThat(v.x()).isEqualTo(6.0);
        assertThat(v.y()).isEqualTo(-9.0);
    }

    @Test
    void physicsComponentIntegratesForceIntoVelocity() {
        GameObject obj = GameObjectFactory.createDynamic("Box", 0, 0, 40, 40, 2.0, Color.RED);
        var physics = obj.getPhysics();

        physics.applyForce(new Vector2D(0, 20)); // F=20, m=2 → a=10
        physics.integrate(1.0);                  // v = 0 + 10*1 = 10

        assertThat(physics.getVelocity().y()).isCloseTo(10.0, within(0.001));
    }

    @Test
    void staticObjectIgnoresAppliedForce() {
        GameObject ground = GameObjectFactory.createStatic("Ground", 0, 500, 800, 30, Color.GRAY);
        var physics = ground.getPhysics();

        physics.applyForce(new Vector2D(0, 9999));
        physics.integrate(1.0);

        assertThat(physics.getVelocity()).isEqualTo(Vector2D.ZERO);
    }
}
