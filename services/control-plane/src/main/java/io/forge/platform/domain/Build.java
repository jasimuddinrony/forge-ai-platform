package io.forge.platform.domain;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

/** Record of an image build for a deployment (populated by the deploy-worker in M1). */
@Entity
@Table(name = "builds")
public class Build {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "deployment_id", nullable = false)
    private UUID deploymentId;

    @Column(nullable = false)
    private String status;

    @Column(name = "image_ref")
    private String imageRef;

    @Column(name = "logs_ref")
    private String logsRef;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    protected Build() { }

    public Build(UUID deploymentId, String status) {
        this.deploymentId = deploymentId;
        this.status = status;
    }

    public UUID getId() { return id; }
    public UUID getDeploymentId() { return deploymentId; }
    public String getStatus() { return status; }
    public String getImageRef() { return imageRef; }
    public String getLogsRef() { return logsRef; }
    public Instant getCreatedAt() { return createdAt; }
}
