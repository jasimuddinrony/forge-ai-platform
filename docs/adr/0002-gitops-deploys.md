# ADR-0002: GitOps (Argo CD) as the deploy mechanism

**Status:** accepted

## Context
The deploy controller must get built images running in the cluster: push-based
(`kubectl apply` from the control plane) vs pull-based GitOps (Argo CD / Flux).

## Decision
**GitOps with Argo CD.** The control plane writes each app's desired state (Deployment +
Service + Ingress manifests) to a Git state repo; Argo CD reconciles the cluster to match.

## Rationale
- Desired state in Git = every deploy is versioned, diffable, auditable for free.
- **Rollback = flip `is_current` / revert the manifest** — Argo re-applies the previous
  version instantly, no rebuild.
- The control plane needs no cluster credentials for deploys; blast radius shrinks.
- Reconciliation heals drift automatically — the same property the self-heal agent builds on.

## Consequences
An extra moving part (Argo CD) and a state repo to manage; deploy status must be read back
from Argo/K8s events into deployment records (structured events pipeline).
