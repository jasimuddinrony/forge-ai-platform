package io.forge.platform.web.dto;

import io.forge.platform.domain.BuildType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** Request body for POST /apps. */
public record CreateAppRequest(
        @NotBlank
        @Pattern(regexp = "^[a-z0-9][a-z0-9-]{1,38}[a-z0-9]$",
                 message = "slug must be lowercase letters, digits and hyphens (3-40 chars)")
        String slug,

        @NotBlank String name,

        BuildType buildType
) {
    public BuildType buildTypeOrDefault() {
        return buildType == null ? BuildType.CODE_DEPLOYED : buildType;
    }
}
