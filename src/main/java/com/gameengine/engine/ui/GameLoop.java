package com.gameengine.engine.ui;

import com.gameengine.engine.entity.GameObject;
import com.gameengine.engine.entity.GameObjectFactory;
import com.gameengine.engine.physics.PhysicsEngine;
import com.gameengine.engine.service.SceneService;
import javafx.animation.AnimationTimer;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Drives the simulation at ~60 fps.
 *
 * Responsibilities:
 *  - Tick physics each frame
 *  - Auto-spawn boxes from the top at a fixed interval
 *  - Accept click-spawned boxes from the UI thread
 *  - Remove boxes that fell off-screen (shouldn't happen with walls, but safety net)
 *  - Render everything
 */
public class GameLoop extends AnimationTimer {

    private static final double NANOS_TO_SECONDS = 1e-9;
    private static final double MAX_DELTA        = 0.033; // cap at ~30 fps minimum
    private static final double SPAWN_INTERVAL   = 0.55;  // seconds between auto-spawns
    private static final int    MAX_OBJECTS      = 120;   // prevent performance death
    private static final double CANVAS_W         = 800;
    private static final double CANVAS_H         = 600;

    private final PhysicsEngine physicsEngine;
    private final GraphicsContext gc;

    // CopyOnWriteArrayList so the UI thread can add click-spawns safely
    private final List<GameObject> objects = new CopyOnWriteArrayList<>();
    private final Random random = new Random();

    private long lastNanoTime   = -1;
    private double spawnTimer   = 0;
    private int    totalSpawned = 0;
    private int    colorIndex   = 0;

    public GameLoop(PhysicsEngine physicsEngine, GraphicsContext gc,
                    List<GameObject> staticObjects) {
        this.physicsEngine = physicsEngine;
        this.gc = gc;
        objects.addAll(staticObjects);
    }

    @Override
    public void handle(long now) {
        if (lastNanoTime < 0) { lastNanoTime = now; return; }

        double dt = Math.min((now - lastNanoTime) * NANOS_TO_SECONDS, MAX_DELTA);
        lastNanoTime = now;
        spawnTimer += dt;

        // Auto-spawn a box from a random X position at the top
        if (spawnTimer >= SPAWN_INTERVAL && dynamicCount() < MAX_OBJECTS) {
            double x   = 40 + random.nextDouble() * (CANVAS_W - 80);
            double size = 22 + random.nextInt(22); // boxes between 22 and 44 px
            spawnBox(x, -size - 5, size, size);
            spawnTimer = 0;
        }

        physicsEngine.update(new ArrayList<>(objects), dt);

        // Remove dynamic objects that somehow escaped below the screen
        objects.removeIf(obj ->
                !obj.getPhysics().isStatic() &&
                obj.getTransform().getPosition().y() > CANVAS_H + 100);

        render(dt);
    }

    /** Spawn a box at the given world position — called from UI on mouse click. */
    public void spawnBoxAt(double x, double y) {
        if (dynamicCount() >= MAX_OBJECTS) return;
        double size = 20 + random.nextInt(24);
        spawnBox(x - size / 2, y - size / 2, size, size);
    }

    // ── private helpers ────────────────────────────────────────────────────────

    private void spawnBox(double x, double y, double w, double h) {
        Color color = SceneService.BOX_COLORS[colorIndex % SceneService.BOX_COLORS.length];
        colorIndex++;
        double mass = 0.8 + random.nextDouble() * 1.4;
        // Give it a slight random horizontal nudge so stacks aren't perfectly vertical
        double vx = (random.nextDouble() - 0.5) * 60;
        GameObject box = GameObjectFactory.createDynamic(
                "box_" + totalSpawned++, x, y, w, h, mass, color);
        box.getPhysics().setVelocity(
                new com.gameengine.engine.physics.Vector2D(vx, 0));
        objects.add(box);
    }

    private long dynamicCount() {
        return objects.stream().filter(o -> !o.getPhysics().isStatic()).count();
    }

    /** Clear canvas, draw background, draw all objects, draw HUD. */
    private void render(double dt) {
        // Dark background
        gc.setFill(Color.web("#0F0F1A"));
        gc.fillRect(0, 0, CANVAS_W, CANVAS_H);

        // Draw each object
        for (GameObject obj : objects) {
            if (!obj.getRender().isVisible()) continue;

            double x = obj.getTransform().getPosition().x();
            double y = obj.getTransform().getPosition().y();
            double w = obj.getTransform().getWidth();
            double h = obj.getTransform().getHeight();
            Color color = obj.getRender().getColor();

            // Static objects get a flat muted look
            if (obj.getPhysics().isStatic()) {
                gc.setFill(color);
                gc.fillRect(x, y, w, h);
            } else {
                // Dynamic boxes: filled with a slightly lighter top edge for depth
                gc.setFill(color);
                gc.fillRect(x, y, w, h);
                gc.setFill(color.brighter().deriveColor(0, 1, 1, 0.4));
                gc.fillRect(x, y, w, 4); // highlight strip on top
                gc.setStroke(color.darker());
                gc.setLineWidth(1.2);
                gc.strokeRect(x, y, w, h);
            }
        }

        // HUD: box count in top-left
        gc.setFill(Color.web("#FFFFFF", 0.55));
        gc.setFont(Font.font("Monospaced", 13));
        gc.fillText("Boxes: " + dynamicCount() + " / " + MAX_OBJECTS, 10, 20);
        gc.fillText("Click to spawn!", 10, 38);
    }
}
