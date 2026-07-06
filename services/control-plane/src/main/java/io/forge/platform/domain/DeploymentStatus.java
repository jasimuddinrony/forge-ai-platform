package io.forge.platform.domain;

/** Lifecycle states a deployment moves through. */
public enum DeploymentStatus {
    QUEUED,
    BUILDING,
    VALIDATING,
    DEPLOYING,
    LIVE,
    FAILED
}
