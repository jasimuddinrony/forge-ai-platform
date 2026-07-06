package io.forge.platform.web.dto;

/** Request body for POST /apps/{id}/deployments. In M1 this also carries the source bundle. */
public record CreateDeploymentRequest(String commitSha) { }
