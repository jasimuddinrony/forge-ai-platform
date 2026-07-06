package io.forge.platform.service;

import io.forge.platform.domain.App;
import io.forge.platform.domain.BuildType;
import io.forge.platform.domain.Environment;
import io.forge.platform.repo.AppRepository;
import io.forge.platform.repo.EnvironmentRepository;
import io.forge.platform.web.error.ConflictException;
import io.forge.platform.web.error.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class AppService {

    private final AppRepository apps;
    private final EnvironmentRepository environments;

    public AppService(AppRepository apps, EnvironmentRepository environments) {
        this.apps = apps;
        this.environments = environments;
    }

    /** Create an app and its default 'dev' environment in one transaction. */
    @Transactional
    public App create(String slug, String name, BuildType buildType) {
        if (apps.existsBySlug(slug)) {
            throw new ConflictException("SLUG_TAKEN", "an app with slug '" + slug + "' already exists");
        }
        App app = apps.save(new App(slug, name, buildType));
        environments.save(new Environment(app.getId(), "dev", null));
        return app;
    }

    @Transactional(readOnly = true)
    public List<App> list() {
        return apps.findAll();
    }

    @Transactional(readOnly = true)
    public App get(UUID id) {
        return apps.findById(id)
                .orElseThrow(() -> new NotFoundException("app " + id + " not found"));
    }
}
