-- Forge — core metadata schema (Milestone 0)
-- Canonical source. Mirrored into services/control-plane/src/main/resources/db/migration
-- so Flyway can apply it on boot. The platform stores METADATA only, never business data.

create extension if not exists "pgcrypto";  -- for gen_random_uuid()

create table apps (
  id            uuid primary key default gen_random_uuid(),
  slug          text unique not null,
  name          text not null,
  build_type    text not null,            -- LOW_CODE | CODE_DEPLOYED | HYBRID
  owner_team_id uuid,
  created_at    timestamptz not null default now(),
  updated_at    timestamptz not null default now(),
  deleted_at    timestamptz
);

create table environments (
  id      uuid primary key default gen_random_uuid(),
  app_id  uuid not null references apps(id),
  name    text not null,                  -- dev | test | prod
  branch  text,
  config  jsonb not null default '{}'
);

create table deployments (
  id          uuid primary key default gen_random_uuid(),
  app_id      uuid not null references apps(id),
  env_id      uuid not null references environments(id),
  commit_sha  text,
  status      text not null,              -- QUEUED|BUILDING|VALIDATING|DEPLOYING|LIVE|FAILED
  is_current  boolean not null default false,
  created_at  timestamptz not null default now()
);

create table builds (
  id            uuid primary key default gen_random_uuid(),
  deployment_id uuid not null references deployments(id),
  status        text not null,
  image_ref     text,
  logs_ref      text,
  created_at    timestamptz not null default now()
);

create index idx_environments_app on environments(app_id);
create index idx_deployments_app  on deployments(app_id);
create index idx_builds_deployment on builds(deployment_id);
