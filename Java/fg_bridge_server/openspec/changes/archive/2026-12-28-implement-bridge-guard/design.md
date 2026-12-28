# Design

## Context

See `proposal.md` for motivation. In current state, `FgBridgeInController` already routes `/bridge/guard` and enforces non-null query inputs, while `FgBridge.guard(...)` is unimplemented and throws. The server already has shared token/session validation and stable epoch generation in `FgServerState`, and existing tests define expected guard wire shape (`ok` + `server_epoch`) at controller and integration boundaries.

## Goals / Non-Goals

**Goals:**
- Implement `/bridge/guard` behavior in `FgBridge` using existing shared validation and serialization patterns.
- Preserve Fantasy Grounds bridge compatibility at the HTTP boundary (query inputs, status/error semantics, success payload shape).
- Keep malformed-input and auth/session failures explicit and non-success-shaped.
- Validate the behavior with endpoint-focused tests in `fg_bridge_server`.

**Non-Goals:**
- Implementing `poll`, `tick`, or `upload`.
- Introducing new auth, session storage, transport, or concurrency primitives.
- Broad refactors across other modules unless required for guard compatibility.

## Decisions

1. **Keep `/bridge/guard` as a query-driven GET contract.**  
   Rationale: Existing endpoint wiring and client/test expectations already rely on this shape, so changing method or parameters would break compatibility.  
   Alternative considered: move guard to structured request payload; rejected due to protocol incompatibility risk.

2. **Reuse `FgServerState.validateIncomingRequest(...)` for guard validation.**  
   Rationale: Maintains consistent token/session checks and state lifecycle behavior across bridge calls.  
   Alternative considered: guard-specific validation logic in controller/service; rejected to avoid drift and duplicated policy.

3. **Return a typed guard response serialized by existing `JsonMapper`.**  
   Rationale: A record/DTO aligned with current hello response usage keeps field naming stable and reduces malformed JSON risk.  
   Alternative considered: manual JSON string assembly; rejected for maintainability and correctness risks.

4. **Capture compatibility and failure behavior with targeted tests near boundary.**  
   Rationale: Controller and integration tests best protect malformed-input handling, status codes, and response contract at the HTTP surface.  
   Alternative considered: only unit testing `FgBridge`; rejected because it misses controller error mapping and end-to-end wire behavior.

## Risks / Trade-offs

- **[Risk] Python reference behavior may differ in subtle guard failure semantics** → **Mitigation:** Document any discovered deviation explicitly in this change and keep the Java endpoint behavior internally consistent with existing bridge patterns.
- **[Risk] Session validation exceptions may not map to the same status as token failures** → **Mitigation:** Add explicit failure-path tests for representative invalid-token and invalid-session cases before considering behavior complete.
- **[Trade-off] Limiting scope to guard leaves adjacent TODO endpoints unchanged** → **Mitigation:** Keep requirements and tasks endpoint-scoped; future changes can extend protocol parity endpoint-by-endpoint.

## Migration Plan

1. Implement `FgBridge.guard(...)` with shared validation and typed success response serialization.
2. Enable/update guard integration test coverage and verify controller guard tests for missing-parameter/error behavior.
3. Run targeted `fg_bridge_server` tests for guard paths before merge.
4. Roll back by reverting guard implementation and related tests if compatibility regressions are observed.
