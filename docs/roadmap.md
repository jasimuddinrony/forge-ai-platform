# Roadmap & milestone plan

**Principle: prove the whole deploy loop locally before touching the cloud.**
`kind` (Kubernetes in Docker) is real Kubernetes — moving to EKS later is a config change, not a rewrite.

## M0 — Local foundation ✅ (this repo)

- docker-compose local infra: Postgres (metadata DB) + Redis (job queue) + image registry
- Spring Boot control-plane API, Flyway-managed core schema (apps · environments · deployments · builds)
- Endpoints: create/list apps, record deployments, rollback (flip `is_current`), health
- Global error handler with **stable, machine-readable error codes** (the AI layer depends on these later)

## M1 — Walking skeleton (the product moment)

> **Definition of done:** `forge deploy ./hello-python` builds an image, deploys it to the local
> cluster, the app answers on a URL, deployment + build records exist, `forge rollback` works,
> and every step happened via API with structured logs.

- `forge` CLI: `deploy` · `apps` · `logs` · `rollback`
- Deploy worker: dequeue job → BuildKit build (Buildpacks auto-detect / Dockerfile) → push to registry
- `kind` + Argo CD: control plane writes manifests to a Git state repo; Argo reconciles
- Ingress + wildcard local DNS so each app gets its own hostname

## M2 — Cloud lift

- Terraform: EKS Auto Mode (Karpenter), Aurora PostgreSQL, ECR, ALB + ACM + Route 53
- Identity-aware proxy + SSO (OIDC/SAML) at the edge
- Same code as M1 — only configuration changes

## M3 — Client SDK & governed connector broker

- Keyless SDK: `platform.db` / `platform.data` / `platform.identity` / `platform.files`
- Resource registry (`data_resources`) + vault-backed credentials; apps receive references, never secrets
- Server-enforced RBAC: an app can only reach resources its owner was granted

## M4 — AI layer (up the maturity ladder)

1. **Validate** — Guardian scans every build (security, permissions, policy)
2. **Auto-fix** — structured build/deploy errors → sandbox → patch → re-run
3. **Authoring** — natural language → generated app (Path A), reusing registry components
4. **Observability Q&A** — "why is my app slow?" answered from logs/metrics
5. **Self-heal** — watch, restart, recover, roll back autonomously (HITL-gated)
6. **Multi-agent reuse** — orchestrator composes sub-agents and existing blocks

## M5 — Governance at scale

- App catalog (one front door), component marketplace, sharing controls
- Usage & cost tracking / showback, SIEM export, immutable audit
