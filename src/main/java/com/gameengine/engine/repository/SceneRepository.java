package com.gameengine.engine.repository;

import com.gameengine.engine.scene.SceneEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data JPA repository for scenes.
 * Provides CRUD operations automatically.
 */
@Repository
public interface SceneRepository extends JpaRepository<SceneEntity, Long> {
    Optional<SceneEntity> findByName(String name);
}
