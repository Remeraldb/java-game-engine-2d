package com.gameengine.engine.scene;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * JPA entity representing a named scene (world) with a gravity setting.
 * A scene contains many game objects stored in the DB.
 */
@Entity
@Table(name = "scene")
public class SceneEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private double gravity;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "scene", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<GameObjectEntity> gameObjects = new ArrayList<>();

    protected SceneEntity() {}

    public SceneEntity(String name, double gravity) {
        this.name = name;
        this.gravity = gravity;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public double getGravity() { return gravity; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public List<GameObjectEntity> getGameObjects() { return gameObjects; }

    public void addGameObject(GameObjectEntity obj) {
        gameObjects.add(obj);
        obj.setScene(this);
    }
}
