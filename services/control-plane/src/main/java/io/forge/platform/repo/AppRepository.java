package io.forge.platform.repo;

import io.forge.platform.domain.App;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AppRepository extends JpaRepository<App, UUID> {
    boolean existsBySlug(String slug);
}
