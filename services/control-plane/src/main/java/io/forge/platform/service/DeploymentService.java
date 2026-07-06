package io.forge.platform.service;

import io.forge.platform.domain.Deployment;
import io.forge.platform.domain.DeploymentStatus;
import io.forge.platform.domain.Environment;
import io.forge.platform.repo.AppRepository;
import io.forge.platform.repo.DeploymentRepository;
import io.forge.platform.repo.EnvironmentRepository;
import io.forge.platform.web.error.ApiException;
import io.forge.platform.web.error.NotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class DeploymentService {

    private final AppRepository apps;
    private final EnvironmentRepository environments;
    private final DeploymentRepository deployments;

    public DeploymentService(AppRepository apps, EnvironmentRepository environments,
                             DeploymentRepository deployments) {
        this.apps = apps;
        this.environments = environments;
        this.deployments = deployments;
    }

    /**
     * Record a new deployment in QUEUED state.
     * In Milestone 1 this enqueues a job for the deploy-worker (build → deploy).
     */
    @Transactional
    public Deployment create(UUID appId, String commitSha) {
        apps.findById(appId)
                .orElseThrow(() -> new NotFoundException("app " + appId + " not found"));
        Environment dev = environments.findFirstByAppIdAndName(appId, "dev")
                .orElseThrow(() -> new NotFoundException("dev environment for app " + appId + " not found"));
        return deployments.save(new Deployment(appId, dev.getId(), commitSha, DeploymentStatus.QUEUED));
    }

    @Transactional(readOnly = true)
    public Deployment get(UUID id) {
        return deployments.findById(id)
                .orElseThrow(() -> new NotFoundException("deployment " + id + " not found"));
    }

    @Transactional(readOnly = true)
    public Optional<Deployment> current(UUID appId) {
        return deployments.findFirstByAppIdAndCurrentTrue(appId);
    }

    /**
     * Roll back: make the prior deployment current again. No rebuild — just flip the flag.
     * (M0 keeps this simple; M1 verifies the target image is still available.)
     */
    @Transactional
    public Deployment rollback(UUID appId) {
        List<Deployment> history = deployments.findByAppIdOrderByCreatedAtDesc(appId);
        if (history.size() < 2) {
            throw new ApiException(HttpStatus.CONFLICT, "NO_PRIOR_DEPLOYMENT",
                    "need at least two deployments to roll back");
        }
        Deployment prior = history.get(1);
        for (Deployment d : history) {
            d.setCurrent(false);
        }
        prior.setCurrent(true);
        prior.setStatus(DeploymentStatus.LIVE);
        deployments.saveAll(history);
        return prior;
    }
}
