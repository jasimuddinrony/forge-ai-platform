# ADR-0004: Polyglot services — Java control plane, Python AI services

**Status:** accepted

## Context
One codebase or several? The control plane is a transactional system of record; the AI
services are a fast-moving ecosystem play.

## Decision
- **Control plane + deploy controller: Spring Boot / Java 21** (+ Flyway, PostgreSQL).
- **AI services (generator, Guardian, agents): Python.**
- **Console: React + TypeScript**, built purely on the public control API.
- Services communicate over HTTP with structured error contracts.

## Rationale
- The control plane wants strong typing, mature transactions and boring reliability.
- The AI ecosystem (agent frameworks, MCP tooling, eval libraries) is Python-first.
- The seam between them is the same public API everyone else uses — which enforces the
  "everything-as-API" discipline and keeps the AI layer honest (no back doors).

## Consequences
Two toolchains to maintain; contract tests on the HTTP seam become mandatory.
