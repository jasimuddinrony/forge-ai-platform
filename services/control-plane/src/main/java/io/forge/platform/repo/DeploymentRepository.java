package io.forge.platform.repo;

import io.forge.platform.domain.Deployment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DeploymentRepository extends JpaRepository<Deployment, UUID> {
    List<Deployment> findByAppIdOrderByCreatedAtDesc(UUID appId);
    Optional<Deployment> findFirstByAppIdAndCurrentTrue(UUID appId);
}
