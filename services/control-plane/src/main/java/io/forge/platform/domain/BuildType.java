package io.forge.platform.domain;

/** How an app is produced — the single discriminator on the unified App entity. */
public enum BuildType {
    LOW_CODE,
    CODE_DEPLOYED,
    HYBRID
}
