package io.forge.platform.web.dto;

import io.forge.platform.domain.App;
import io.forge.platform.domain.BuildType;

import java.time.Instant;
import java.util.UUID;

/** Response shape for an app. */
public record AppResponse(
        UUID id,
        String slug,
        String name,
        BuildType buildType,
        UUID currentDeploymentId,
        Instant createdAt
) {
    public static AppResponse from(App a, UUID currentDeploymentId) {
        return new AppResponse(a.getId(), a.getSlug(), a.getName(),
                a.getBuildType(), currentDeploymentId, a.getCreatedAt());
    }
}
