package io.forge.platform.web.dto;

import io.forge.platform.domain.Deployment;
import io.forge.platform.domain.DeploymentStatus;

import java.time.Instant;
import java.util.UUID;

/** Response shape for a deployment. */
public record DeploymentResponse(
        UUID id,
        UUID appId,
        UUID envId,
        String commitSha,
        DeploymentStatus status,
        boolean current,
        Instant createdAt
) {
    public static DeploymentResponse from(Deployment d) {
        return new DeploymentResponse(d.getId(), d.getAppId(), d.getEnvId(),
                d.getCommitSha(), d.getStatus(), d.isCurrent(), d.getCreatedAt());
    }
}
