package com.gameengine.engine.scene;

import jakarta.persistence.*;

/**
 * JPA entity for persisting game object configuration.
 * Stores initial position, size, mass, and appearance.
 */
@Entity
@Table(name = "game_object")
public class GameObjectEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false) private double x;
    @Column(nullable = false) private double y;
    @Column(nullable = false) private double width;
    @Column(nullable = false) private double height;
    @Column(nullable = false) private double mass;

    @Column(name = "is_static", nullable = false)
    private boolean isStatic;

    @Column(name = "color_hex", nullable = false)
    private String colorHex;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "scene_id", nullable = false)
    private SceneEntity scene;

    protected GameObjectEntity() {}

    public GameObjectEntity(String name, double x, double y, double width,
                            double height, double mass, boolean isStatic, String colorHex) {
        this.name = name;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.mass = mass;
        this.isStatic = isStatic;
        this.colorHex = colorHex;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getWidth() { return width; }
    public double getHeight() { return height; }
    public double getMass() { return mass; }
    public boolean isStatic() { return isStatic; }
    public String getColorHex() { return colorHex; }
    public SceneEntity getScene() { return scene; }
    void setScene(SceneEntity scene) { this.scene = scene; }
}
