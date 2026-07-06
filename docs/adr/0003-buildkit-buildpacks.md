# ADR-0003: BuildKit + Cloud Native Buildpacks for image builds

**Status:** accepted

## Context
Users bring arbitrary code (Python, Node, Go, PHP…). The platform must turn it into a
runnable image without users writing Dockerfiles — but without forbidding them either.
Considered: Nixpacks (maintenance-only), Railpack (young), Buildpacks, plain Dockerfile.

## Decision
**Rootless BuildKit** running as isolated Kubernetes Jobs, with **Cloud Native Buildpacks**
for stack auto-detection. A user-supplied Dockerfile always wins if present.

## Rationale
- Rootless + jobs: no Docker daemon on nodes, builds can't escape their sandbox.
- Buildpacks give "it just deploys" for the 90% case (Path A output included); Dockerfile
  keeps the pro-code escape hatch.
- BuildKit layer caching keeps rebuild times to the app-code layer only.
- Deterministic output: same code ⇒ same image, which the validation/audit story relies on.

## Consequences
Buildpack images are larger than hand-tuned ones; acceptable for internal apps. Watch
Railpack as a future replacement for detection.
