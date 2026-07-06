# ADR-0006: AI is layer 7 — a consumer of platform primitives, not a bolt-on

**Status:** accepted

## Context
It is tempting to build "the AI app builder" first and the platform underneath later.
Studying reference platforms showed the opposite ordering is what survives.

## Decision
Build the platform as a **deployment engine first** (layers 1–6: domain model → control
API → deploy engine → gateway → SDK → broker/registry), then ship the **AI layer on top**
as a consumer of those primitives — climbing a maturity ladder:
validate → auto-fix → authoring → observability Q&A → self-heal → multi-agent reuse.

## Rationale
- An agent is only as good as the tools it calls. Clean primitives (everything-as-API,
  structured error codes, declarative state, machine-readable blocks, event timeline,
  server-enforced RBAC) are cheap to adopt on day one and impossible to retrofit.
- The AI layer holding *no special power* is the security model: agent actions pass the
  same gateway, RBAC and audit as human actions, with HITL gates on sensitive steps.
- Each ladder rung ships value alone (Guardian validation is useful before any
  generation exists).

## Consequences
The demo-able "wow" (NL → app) arrives later than a bolt-on approach would deliver it —
accepted, because the bolt-on version cannot be governed and would be rebuilt anyway.
