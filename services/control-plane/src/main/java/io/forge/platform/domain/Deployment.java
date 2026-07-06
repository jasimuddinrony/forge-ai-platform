package io.forge.platform.domain;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

/** One attempt to ship a version of an app. Rollback = flip is_current. */
@Entity
@Table(name = "deployments")
public class Deployment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "app_id", nullable = false)
    private UUID appId;

    @Column(name = "env_id", nullable = false)
    private UUID envId;

    @Column(name = "commit_sha")
    private String commitSha;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeploymentStatus status;

    @Column(name = "is_current", nullable = false)
    private boolean current;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    protected Deployment() { }

    public Deployment(UUID appId, UUID envId, String commitSha, DeploymentStatus status) {
        this.appId = appId;
        this.envId = envId;
        this.commitSha = commitSha;
        this.status = status;
        this.current = false;
    }

    public UUID getId() { return id; }
    public UUID getAppId() { return appId; }
    public UUID getEnvId() { return envId; }
    public String getCommitSha() { return commitSha; }
    public DeploymentStatus getStatus() { return status; }
    public boolean isCurrent() { return current; }
    public Instant getCreatedAt() { return createdAt; }

    public void setStatus(DeploymentStatus status) { this.status = status; }
    public void setCurrent(boolean current) { this.current = current; }
}
