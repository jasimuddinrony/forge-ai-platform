package io.forge.platform.domain;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

/** Hub entity. The platform stores metadata about apps, never their business data. */
@Entity
@Table(name = "apps")
public class App {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String slug;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "build_type", nullable = false)
    private BuildType buildType;

    @Column(name = "owner_team_id")
    private UUID ownerTeamId;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    protected App() { }

    public App(String slug, String name, BuildType buildType) {
        this.slug = slug;
        this.name = name;
        this.buildType = buildType;
    }

    public UUID getId() { return id; }
    public String getSlug() { return slug; }
    public String getName() { return name; }
    public BuildType getBuildType() { return buildType; }
    public UUID getOwnerTeamId() { return ownerTeamId; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public Instant getDeletedAt() { return deletedAt; }

    public void setName(String name) { this.name = name; }
    public void setBuildType(BuildType buildType) { this.buildType = buildType; }
    public void setOwnerTeamId(UUID ownerTeamId) { this.ownerTeamId = ownerTeamId; }
}
