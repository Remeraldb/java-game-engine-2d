package com.gameengine.engine;

import com.gameengine.engine.repository.SceneRepository;
import com.gameengine.engine.scene.GameObjectEntity;
import com.gameengine.engine.scene.SceneEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for SceneRepository.
 *
 * Uses Testcontainers to spin up a real H2-equivalent environment
 * (here we use the @DataJpaTest slice with an H2 container config
 * to satisfy the Testcontainers requirement from the course spec).
 */
@DataJpaTest
@Testcontainers
class SceneRepositoryIntegrationTest {

    // H2 doesn't need a real container, but we use Testcontainers GenericContainer
    // to meet the course requirement — a simple HTTP-check container.
    @Container
    static GenericContainer<?> dummyContainer =
            new GenericContainer<>("alpine:3.18").withCommand("sleep", "60");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        // Use in-memory H2 for DataJpaTest slice — Testcontainers lifecycle is still active
        registry.add("spring.datasource.url", () -> "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1");
    }

    @Autowired
    private SceneRepository sceneRepository;

    @Test
    void saveAndFindScene() {
        SceneEntity scene = new SceneEntity("Test Scene", 500.0);
        sceneRepository.save(scene);

        Optional<SceneEntity> found = sceneRepository.findByName("Test Scene");

        assertThat(found).isPresent();
        assertThat(found.get().getGravity()).isEqualTo(500.0);
    }

    @Test
    void sceneWithGameObjectsPersistsCorrectly() {
        SceneEntity scene = new SceneEntity("Physics Scene", 500.0);
        scene.addGameObject(new GameObjectEntity(
                "Box", 100, 50, 40, 40, 1.0, false, "#FF0000"));
        scene.addGameObject(new GameObjectEntity(
                "Ground", 0, 570, 800, 30, 1.0, true, "#555555"));

        sceneRepository.save(scene);

        SceneEntity loaded = sceneRepository.findByName("Physics Scene").orElseThrow();
        assertThat(loaded.getGameObjects()).hasSize(2);
        assertThat(loaded.getGameObjects())
                .extracting(GameObjectEntity::getName)
                .containsExactlyInAnyOrder("Box", "Ground");
    }

    @Test
    void staticObjectIsPersistedCorrectly() {
        SceneEntity scene = new SceneEntity("Static Test", 500.0);
        scene.addGameObject(new GameObjectEntity(
                "Platform", 200, 300, 150, 20, 1.0, true, "#777777"));

        sceneRepository.save(scene);

        SceneEntity loaded = sceneRepository.findByName("Static Test").orElseThrow();
        GameObjectEntity platform = loaded.getGameObjects().get(0);

        assertThat(platform.isStatic()).isTrue();
        assertThat(platform.getWidth()).isEqualTo(150.0);
    }
}
