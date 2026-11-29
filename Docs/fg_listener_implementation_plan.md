# fg_listener Implementation Plan

## Session handoff (2026-11-29)

### Current branch and commit context

- Working branch for this effort: `rmcdouga-newlistener-implementation`
- Base intent: continue work that must be rooted on `20261111_NewListener`
- Current checkpoint commit: `3f68c4a`

### Source-of-truth mapping for the migration

- Behavioral reference file: `/Users/robmcdougall/git/FG_MCP_SERVER/listener.py` (external source repo)
- Java destination project: `Java/fg_listener` in this repository
- This is a **cross-repo behavioral migration** with intentional redesign boundaries.

### Decisions locked in this session

- Keep **vertical slice** implementation order (not horizontal layer-first).
- Use **Spring AI in-process** worker strategy (not Codex subprocess parity first).
- Keep phase-1 parity for:
  - runtime modes (`--check`, `--once`, campaign lock/auto semantics),
  - security hardening behavior,
  - reply contract and validation loop shape,
  - deterministic timeout cleanup behavior.
- Maintain file-backed state + single-instance lock semantics early.
- Follow TDD using existing deps in `fg_listener` (JUnit, AssertJ, WireMock).

### Recommended resume point

Start fresh at Slice 1 and re-implement it with TDD:

1. Define/lock bridge contract models for `/api/status`, `/api/chat/queries`, and `/api/command`.
2. Define/lock domain lifecycle vocabulary (session identity, campaign lock, cursor, query/job states).
3. Add or rewrite tests first (unit + WireMock) to capture desired Slice 1 behavior.
4. Implement until tests pass, then proceed to Slice 2 (state store + runtime lock).

## Scope and decisions

- Source/target: cross-repo migration (`listener.py` as behavioral reference; `Java/fg_listener` as destination).
- Architecture: componentized redesign (bounded components, not one monolithic loop).
- Worker model: Spring AI in-process now.
- Durability/safety parity: keep lock + file state + timeout cleanup + env hardening.
- Delivery strategy: vertical capability slices; core path first; fast paths later.
- Quality bar: TDD per slice using existing project dependencies (JUnit, AssertJ, WireMock).

## Ordered TODO backlog (vertical slices)

1. **Bridge contracts + domain model**
   - Finalize immutable models for `/api/status`, `/api/chat/queries`, `/api/command`, and query/job lifecycle states.
   - Normalize terms: session identity, campaign lock, cursor, query/job status.

2. **State store + single-instance runtime**
   - Implement file-backed `ListenerStateStore` (JSON) and lockfile singleton guard.
   - Persist cursor/jobs and interrupted-job recovery semantics (`running`/`applying`/`posting` -> `uncertain`).

3. **Polling/session-guard (core loop skeleton)**
   - Build poller with campaign/session matching and cursor advancement behavior.
   - Include `--check`/`--once`/campaign lock parity via Spring config + args.

4. **Spring AI planner (in-process worker)**
   - Implement prompt builder + strict response contract validation:
     `text`, `spoiler_free`, `host_only`, `changes_json`, optional `notes_json`.
   - Enforce type/size validation and reject malformed worker output.

5. **Plan validation + correction**
   - Port parse/validate behavior for `changes_json`.
   - Implement one-shot correction pass on validation error, then fail safe with no edits.

6. **Apply pipeline**
   - Implement `request_apply` command path, partial-failure handling, and no-retry semantics.
   - Keep cache/optimization out of this milestone (core path only).

7. **Reply delivery**
   - Implement `chat_reply` posting with visibility logic (`host_only`, spoiler flags, private/public handling).
   - Enforce “delivered or duplicate” success semantics.

8. **Failure-path reliability**
   - Add deterministic, stage-tagged failure handling and best-effort failure notice reply.
   - Add timeout/termination cleanup semantics to prevent orphaned executions.

9. **Security parity**
   - Implement execution/environment hardening parity (no implicit API-key fallback behavior).
   - Keep untrusted-input treatment explicit at boundaries.

10. **Operational shell**
    - Logging, PID metadata, stop-file behavior, startup/shutdown hooks, check-mode output contract.

11. **Fast-path features (deferred)**
    - Add direct facts, reply cache, RAG prefetch, and narrative notes as separate opt-in modules.

12. **Test expansion (continuous TDD gate)**
    - Unit tests for domain/state/prompt/validation logic.
    - WireMock contract tests for bridge endpoints and failure modes.
    - Integration tests for end-to-end flow: poll -> plan -> validate/apply -> reply.

## Recommended implementation order

Implement slices in order: **1 -> 2 -> 3 -> 4 -> 5 -> 6 -> 7 -> 8 -> 9 -> 10**, then **11**, while enforcing **12 continuously** using red-green-refactor for each slice.
