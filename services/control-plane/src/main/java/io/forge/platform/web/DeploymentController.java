package io.forge.platform.web;

import io.forge.platform.domain.Deployment;
import io.forge.platform.service.DeploymentService;
import io.forge.platform.web.dto.CreateDeploymentRequest;
import io.forge.platform.web.dto.DeploymentResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
public class DeploymentController {

    private final DeploymentService deployments;

    public DeploymentController(DeploymentService deployments) {
        this.deployments = deployments;
    }

    @PostMapping("/apps/{appId}/deployments")
    public ResponseEntity<DeploymentResponse> create(@PathVariable UUID appId,
                                                     @RequestBody(required = false) CreateDeploymentRequest req) {
        String commitSha = req == null ? null : req.commitSha();
        Deployment d = deployments.create(appId, commitSha);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(DeploymentResponse.from(d));
    }

    @GetMapping("/deployments/{id}")
    public DeploymentResponse get(@PathVariable UUID id) {
        return DeploymentResponse.from(deployments.get(id));
    }

    @PostMapping("/apps/{appId}/rollback")
    public DeploymentResponse rollback(@PathVariable UUID appId) {
        return DeploymentResponse.from(deployments.rollback(appId));
    }
}
