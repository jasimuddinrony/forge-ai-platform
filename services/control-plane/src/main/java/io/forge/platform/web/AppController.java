package io.forge.platform.web;

import io.forge.platform.domain.App;
import io.forge.platform.domain.Deployment;
import io.forge.platform.service.AppService;
import io.forge.platform.service.DeploymentService;
import io.forge.platform.web.dto.AppResponse;
import io.forge.platform.web.dto.CreateAppRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/apps")
public class AppController {

    private final AppService appService;
    private final DeploymentService deploymentService;

    public AppController(AppService appService, DeploymentService deploymentService) {
        this.appService = appService;
        this.deploymentService = deploymentService;
    }

    @PostMapping
    public ResponseEntity<AppResponse> create(@Valid @RequestBody CreateAppRequest req) {
        App app = appService.create(req.slug(), req.name(), req.buildTypeOrDefault());
        return ResponseEntity.status(HttpStatus.CREATED).body(AppResponse.from(app, null));
    }

    @GetMapping
    public List<AppResponse> list() {
        return appService.list().stream()
                .map(a -> AppResponse.from(a, currentDeploymentId(a.getId())))
                .toList();
    }

    @GetMapping("/{id}")
    public AppResponse get(@PathVariable UUID id) {
        App app = appService.get(id);
        return AppResponse.from(app, currentDeploymentId(id));
    }

    private UUID currentDeploymentId(UUID appId) {
        return deploymentService.current(appId).map(Deployment::getId).orElse(null);
    }
}
