package io.forge.platform.domain;

import jakarta.persistence.*;

import java.util.UUID;

/** A deployment target for an app (dev / test / prod). */
@Entity
@Table(name = "environments")
public class Environment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "app_id", nullable = false)
    private UUID appId;

    @Column(nullable = false)
    private String name;

    private String branch;

    protected Environment() { }

    public Environment(UUID appId, String name, String branch) {
        this.appId = appId;
        this.name = name;
        this.branch = branch;
    }

    public UUID getId() { return id; }
    public UUID getAppId() { return appId; }
    public String getName() { return name; }
    public String getBranch() { return branch; }
}
