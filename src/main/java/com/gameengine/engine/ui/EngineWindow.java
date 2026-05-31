package com.gameengine.engine.ui;

import com.gameengine.engine.entity.GameObject;
import com.gameengine.engine.physics.PhysicsEngine;
import com.gameengine.engine.service.SceneService;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import org.springframework.context.ApplicationContext;

import java.util.List;

/**
 * Main JavaFX window.
 *
 * Controls:
 *  - ▶ Start / ⏸ Pause — toggle simulation
 *  - ↺ Reset           — clear all dynamic objects, reload static geometry
 *  - Click on canvas   — spawn a box at the cursor position
 */
public class EngineWindow extends Application {

    private static final int CANVAS_W = 800;
    private static final int CANVAS_H = 600;

    private static ApplicationContext springContext;

    private GameLoop gameLoop;
    private boolean running = false;

    public static void setSpringContext(ApplicationContext context) {
        springContext = context;
    }

    @Override
    public void start(Stage stage) {
        PhysicsEngine physicsEngine = springContext.getBean(PhysicsEngine.class);
        SceneService  sceneService  = springContext.getBean(SceneService.class);

        Canvas canvas = new Canvas(CANVAS_W, CANVAS_H);
        var gc = canvas.getGraphicsContext2D();

        // Draw initial dark background before simulation starts
        gc.setFill(Color.web("#0F0F1A"));
        gc.fillRect(0, 0, CANVAS_W, CANVAS_H);

        // ── Toolbar ────────────────────────────────────────────────────────────
        Button startBtn  = new Button("▶  Start");
        Button resetBtn  = new Button("↺  Reset");
        Label  hintLabel = new Label("Click canvas to spawn boxes");
        hintLabel.setStyle("-fx-text-fill: #888; -fx-font-size: 12px;");

        startBtn.setOnAction(e -> {
            if (!running) {
                gameLoop.start();
                running = true;
                startBtn.setText("⏸  Pause");
            } else {
                gameLoop.stop();
                running = false;
                startBtn.setText("▶  Start");
            }
        });

        resetBtn.setOnAction(e -> {
            if (running) {
                gameLoop.stop();
                running = false;
                startBtn.setText("▶  Start");
            }
            // Build a fresh loop from the static geometry — all dynamic boxes gone
            gameLoop = buildLoop(physicsEngine, sceneService, gc);
            gc.setFill(Color.web("#0F0F1A"));
            gc.fillRect(0, 0, CANVAS_W, CANVAS_H);
        });

        // Click on the canvas → tell the running loop to spawn a box there
        canvas.setOnMouseClicked(e -> {
            if (running) gameLoop.spawnBoxAt(e.getX(), e.getY());
        });

        // ── Layout ─────────────────────────────────────────────────────────────
        HBox toolbar = new HBox(10, startBtn, resetBtn, hintLabel);
        toolbar.setPadding(new Insets(7));
        toolbar.setStyle("-fx-background-color: #13131F;");

        BorderPane root = new BorderPane(canvas);
        root.setBottom(toolbar);
        root.setStyle("-fx-background-color: #0F0F1A;");

        gameLoop = buildLoop(physicsEngine, sceneService, gc);

        stage.setScene(new Scene(root));
        stage.setTitle("2D Game Engine — Box Stacking Demo");
        stage.setResizable(false);
        stage.show();
    }

    private GameLoop buildLoop(PhysicsEngine physicsEngine,
                                SceneService sceneService,
                                javafx.scene.canvas.GraphicsContext gc) {
        List<GameObject> statics = sceneService.loadStaticObjects();
        return new GameLoop(physicsEngine, gc, statics);
    }
}
