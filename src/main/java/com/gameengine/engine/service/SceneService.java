package com.gameengine.engine.service;

import com.gameengine.engine.entity.GameObject;
import com.gameengine.engine.entity.GameObjectFactory;
import com.gameengine.engine.repository.SceneRepository;
import com.gameengine.engine.scene.GameObjectEntity;
import com.gameengine.engine.scene.SceneEntity;
import jakarta.annotation.PostConstruct;
import javafx.scene.paint.Color;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Manages scene data: seeds the static geometry (ground + walls) on startup,
 * and provides helpers to convert DB records → runtime GameObjects.
 */
@Service
public class SceneService {

    // Palette of vivid colors for spawned boxes
    public static final Color[] BOX_COLORS = {
        Color.web("#E74C3C"), Color.web("#3498DB"), Color.web("#2ECC71"),
        Color.web("#F39C12"), Color.web("#9B59B6"), Color.web("#1ABC9C"),
        Color.web("#E67E22"), Color.web("#E91E63"), Color.web("#00BCD4"),
        Color.web("#CDDC39")
    };

    private final SceneRepository sceneRepository;

    public SceneService(SceneRepository sceneRepository) {
        this.sceneRepository = sceneRepository;
    }

    /** Seed only the static geometry (ground + left/right walls) into the DB. */
    @PostConstruct
    @Transactional
    public void seedDefaultScene() {
        if (sceneRepository.findByName("Demo Scene").isPresent()) return;

        SceneEntity scene = new SceneEntity("Demo Scene", 980.0);

        // Ground
        scene.addGameObject(new GameObjectEntity(
                "Ground", 0, 570, 800, 30, 1, true, "#444455"));
        // Left wall
        scene.addGameObject(new GameObjectEntity(
                "WallLeft", -10, 0, 10, 600, 1, true, "#333344"));
        // Right wall
        scene.addGameObject(new GameObjectEntity(
                "WallRight", 800, 0, 10, 600, 1, true, "#333344"));
        // One low platform to make piles look more interesting
        scene.addGameObject(new GameObjectEntity(
                "Platform", 270, 430, 260, 18, 1, true, "#556677"));

        sceneRepository.save(scene);
    }

    /** Load only the static geometry from the DB. */
    @Transactional(readOnly = true)
    public List<GameObject> loadStaticObjects() {
        SceneEntity scene = sceneRepository.findByName("Demo Scene")
                .orElseThrow(() -> new IllegalStateException("Demo scene not found"));

        return scene.getGameObjects().stream()
                .filter(GameObjectEntity::isStatic)
                .map(this::toGameObject)
                .collect(Collectors.toList());
    }

    private GameObject toGameObject(GameObjectEntity entity) {
        Color color = Color.web(entity.getColorHex());
        return GameObjectFactory.createStatic(
                entity.getName(), entity.getX(), entity.getY(),
                entity.getWidth(), entity.getHeight(), color);
    }
}
