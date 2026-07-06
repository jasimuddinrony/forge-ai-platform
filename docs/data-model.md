# Data model — platform metadata DB

**Rule #1: the platform stores metadata only.** Business data never enters the platform DB;
apps reach it through the governed connector broker. Every table carries `id` (UUID PK),
`created_at`, `updated_at`, and soft-delete.

**Hub entity = `apps`.** One unified App entity covers every kind of build via a
`build_type` discriminator: `low_code | code_deployed | hybrid` — so AI-built, no-code and
hand-coded apps share one lifecycle, one catalog, one governance model.

## Core tables (Milestone 0 — implemented)

| Table | Purpose | Key columns |
|---|---|---|
| `apps` | The hub. One row per application | `slug`, `name`, `build_type`, `lifecycle`, `owner_team_id` |
| `environments` | dev/test/prod per app | `app_id` →, `name`, `branch`, `config` |
| `deployments` | Every deploy attempt, forever | `app_id` →, `environment_id` →, `commit_sha`, `status`, **`is_current`** |
| `builds` | Build execution per deployment | `deployment_id` →, `status`, `logs_ref` |

**Rollback = flip `is_current`** to a previous deployment row and let GitOps re-apply its
manifest. History is data, so rollback is instant and auditable — no rebuild.

## Full model (M3+)

| Group | Tables | Notes |
|---|---|---|
| Identity & ownership | `users`, `teams`, `team_members` | Mirrored from SSO; teams own apps |
| Sharing | `app_shares` | Who can open/edit an app |
| Data & secrets | `data_resources`, `app_resources`, `secrets` | Resource registered once; credentials in vault (`ciphertext` only); apps link via `app_resources` per environment and get env-var references at runtime |
| Reuse (fusion) | `components` | kind (skill/connector/MCP/template), version, `source_ref` — the marketplace registry |
| Automation | `workflows` | cron / webhook / approval flows |
| Governance | `permissions` (principal, role, scope), `audit_logs` (actor, action, target, ts) | RBAC is server-enforced; every action audited |
| Cost | `usage_records` | app/team metric per period — showback |

## Why this shape

- **Deployments as immutable history + one pointer (`is_current`)** makes rollback trivial and
  gives the AI layer a clean event timeline to reason over.
- **`data_resources` / `app_resources` indirection** means credentials live in exactly one
  place (the vault), grants are per-app + per-environment, and revocation is one row.
- **A single `apps` hub** lets the catalog, permissions, audit and cost views treat every
  app the same regardless of how it was built.
