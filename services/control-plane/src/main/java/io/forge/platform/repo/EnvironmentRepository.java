package io.forge.platform.repo;

import io.forge.platform.domain.Environment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EnvironmentRepository extends JpaRepository<Environment, UUID> {
    List<Environment> findByAppId(UUID appId);
    Optional<Environment> findFirstByAppIdAndName(UUID appId, String name);
}
