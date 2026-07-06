package io.forge.platform.repo;

import io.forge.platform.domain.Build;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface BuildRepository extends JpaRepository<Build, UUID> {
}
