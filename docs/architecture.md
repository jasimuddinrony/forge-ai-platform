# Architecture deep-dive

This document expands the README's overview into the full 8-layer system view and the
detailed build / deploy / run walkthroughs.

## 1. Full system architecture (8 layers)

A live request flows top → bottom. Everything sits inside the corporate trust boundary
(VPN + SSO); every caller is a verified employee.

| # | Layer | Components |
|---|---|---|
| 01 | **Clients & access** | Console (React/TS) · `forge` CLI / Git push · deployed apps / mobile · VPN boundary |
| 02 | **Edge & gateway** | Identity-aware proxy · SSO (OIDC/SAML) · ALB + Ingress (routes `*.apps.internal`) · wildcard TLS + DNS |
| 03 | **Control plane** (Spring Boot) | Control-plane API · deploy controller · governed data broker · client SDK backend |
| 04 | **AI services** (Python) | Generator (Path A) · Guardian · agent orchestrator · AI SDK |
| 05 | **Build & release** | BuildKit (K8s Jobs) · Dockerfile / Buildpacks (Python · Node · Go · PHP) · image registry · Argo CD (GitOps) |
| 06 | **Runtime substrate** | Kubernetes (EKS Auto Mode) · app containers · S3 + CloudFront static tier · Karpenter + KEDA autoscaling |
| 07 | **Platform data & state** (metadata only) | PostgreSQL (Aurora) · Redis/Valkey · Secrets Manager + ESO · audit log |
| 08 | **Connected sources** (only via broker) | ERP / internal platforms · internal DBs/APIs · external SaaS/APIs · data lakes & warehouses |

Design rule: **the platform DB stores metadata only** (layer 07); business data stays in
layer 08 and is reached exclusively through the broker in layer 03.

## 2. Build process

```
source bundle → detect (Buildpacks/Dockerfile) → BuildKit build → OCI image → scan → push registry (app:deploy-N)
```

- **Isolated & secure** — each build runs as a Kubernetes Job with **rootless BuildKit**;
  no Docker daemon on the nodes.
- **Deterministic & fast** — same code ⇒ same image; unchanged layers (OS base, runtime,
  dependencies) come from cache, so typical rebuilds only rebuild the app-code layer.
- **Observed & self-healing** — logs stream live to the UI; a build record is written; on
  failure a **structured error code** is emitted → the AI fix agent patches in a sandbox
  and re-runs.

## 3. Deploy process (GitOps)

```
deploy controller → manifest to Git (desired state) → Argo CD reconcile → rolling update → health gate → publish (Ingress+TLS+DNS) → live (is_current)
```

- The control plane never touches the cluster imperatively: it **writes the desired state
  to Git** and Argo CD makes the cluster match. Every change is versioned and audited.
- **Zero-downtime**: rolling update keeps the old version serving until the new one passes
  its readiness gate, then shifts traffic.
- **Instant rollback**: flip `is_current` (or revert the manifest) → Argo re-applies the
  previous version. No rebuild. Production rollbacks are HITL-gated and audited.

## 4. Run process

```
request → wildcard DNS (*.apps.internal) → Ingress/ALB → Service → Pods (namespace per app)
```

- A Kubernetes Deployment keeps N replicas and restarts crashed pods; if a node dies,
  pods reschedule elsewhere.
- **Two scaling layers**: HPA/KEDA scale pods by load (scale-to-zero for idle apps);
  Karpenter adds/removes nodes underneath.
- **Namespace per app** for isolation; pure-static apps are served from object storage +
  CDN and bypass the cluster entirely.
- New apps get a subdomain automatically; auto-TLS via cert-manager; everything behind VPN.

## 5. App-to-app communication & data sharing

Rule: **apps call each other's APIs through the gateway — never each other's database.**

- App A1 → Gateway → App A3's API: identity-checked, RBAC-enforced, audited.
- Shared data: register the DB once as a `data_resource`; A1 and A2 access it **via the
  broker** with scoped grants. A3's private DB stays private.
- Async patterns go through an event/message queue, also brokered.

## 6. Gateway

One front door for humans, apps and agents:

1. **Identity** — every request carries a verified employee identity (SSO) or a scoped
   app/agent identity.
2. **Routing** — host-based routing to app namespaces.
3. **RBAC** — server-enforced; the model applies equally to UI clicks, API calls, app-to-app
   calls, and AI tool calls.
4. **Audit** — every crossing is an event in the audit log (exportable to SIEM).

## 7. Governed connector broker

- A data source is registered **once** as a resource; credentials go to the vault.
- Apps link to resources per environment (`app_resources`) and receive **references**,
  injected as env vars at runtime — never raw credentials.
- Grants are per-app + per-user-scope: an AI-generated app can never read data its creator
  couldn't read.

## 8. AI layer (layer 7 of the foundation)

The agent orchestrator plans, routes to sub-agents (generator, Guardian, fix, self-heal)
and merges results. All tool use goes through an **MCP tool gateway + policy layer** that
blocks unauthorized actions and runs inside the requesting user's RBAC.

The AI layer holds no special power: it consumes the same primitives as everyone else —
the control API, structured errors, the component registry and the broker. That is why the
six substrate disciplines (everything-as-API, structured error codes, declarative state,
machine-readable blocks, event timeline as data, server-enforced RBAC) are applied from
Milestone 0, long before any model is wired in.

## 9. Reference platforms studied

Code hosts: Vercel, Heroku, Render, Railway, Netlify. Dev portals: Backstage, Humanitec.
Internal-platform precedents: Shopify's internal app platform (50,000+ internal sites).
Low-code/AI builders: Retool, Superblocks, Power Platform, Replit.

The gap this design fills: each of those tools covers one column (hosting *or* low-code
*or* AI generation); none combine **internal-first + governed company data + one platform
for code, low-code and AI** — which is precisely the moat of building it in-house.
