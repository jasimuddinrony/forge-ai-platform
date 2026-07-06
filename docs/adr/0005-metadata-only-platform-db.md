# ADR-0005: The platform DB stores metadata only

**Status:** accepted

## Context
Where does app business data live? Letting apps write into the platform database is the
fast path to an unscalable, un-governable blob.

## Decision
The platform database holds **management metadata only**: apps, environments, deployments,
builds, resources, secrets (ciphertext), permissions, audit, usage. Business data stays in
**connected sources**, reached exclusively through the **governed connector broker**.

## Rationale
- Clean blast radius: platform outages never corrupt business data and vice versa.
- Governance is enforceable at one choke point (the broker), not scattered across schemas.
- Credentials live in the vault exactly once; apps get per-environment references,
  injected at runtime. Revocation is deleting one grant row.
- An AI-built app can never reach data its creator couldn't — the broker checks the
  creator's scope server-side on every access.

## Consequences
Apps needing their own storage get a provisioned/registered resource (built-in app DB as a
resource type), not tables in the platform DB.
