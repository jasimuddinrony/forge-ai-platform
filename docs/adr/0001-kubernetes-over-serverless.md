# ADR-0001: Kubernetes as the runtime substrate (over serverless / Docker Swarm)

**Status:** accepted

## Context
Every deployed app needs somewhere to run. Options considered: per-app servers (status quo
pain), Docker Swarm, serverless/FaaS, managed PaaS (Coolify/Dokploy), Kubernetes.

## Decision
One shared **Kubernetes** substrate: `kind` locally, **EKS Auto Mode** (Karpenter) in the
cloud. Pure-static apps are served from object storage + CDN, bypassing the cluster.

## Rationale
- Namespace-per-app gives isolation without per-app infrastructure.
- The declarative model (desired state, reconciliation) is exactly what a deployment
  engine and an AI operator need to reason about.
- kind → EKS is a config change, not a rewrite; the local walking skeleton is the real thing.
- Buy-not-build alternatives (Coolify, Dokploy) are code-deploy-only: no governed data
  broker, no per-request RBAC, no AI path — the platform's actual differentiators.
- Serverless scale-to-zero is still available *inside* K8s via KEDA (deferred).

## Consequences
Higher initial ops complexity than a PaaS; mitigated by EKS Auto Mode and by proving the
loop locally first (M1) before any cloud spend (M2).
