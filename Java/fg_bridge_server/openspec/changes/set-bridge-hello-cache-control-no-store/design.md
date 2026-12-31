# Design

## Context

The `/bridge/hello` controller currently returns a raw JSON string, while its validation errors are rendered by controller exception handlers and loopback violations are completed by the existing `BridgeLoopbackBoundaryFilter`. The Python reference applies `Cache-Control: no-store` in its common reply path, so a success-only controller change would leave Java error responses incompatible. See `proposal.md` for motivation and `specs/bridge-hello/spec.md` for the behavioral contract.

## Goals / Non-Goals

**Goals:**
- Attach the exact `Cache-Control: no-store` header to successful and rejected `/bridge/hello` GET responses.
- Apply the policy before a request can be short-circuited by bridge boundary validation.
- Preserve existing status codes, JSON bodies, state transitions, session/epoch behavior, and authentication rules.

**Non-Goals:**
- Change cache behavior for other `/bridge/*` endpoints.
- Change payload format, failure precedence, or controller exception handling.
- Add dependencies or coordinated changes in Fantasy Grounds or the Python bridge.

## Decisions

### Set the header in hello response handling paths

Set `Cache-Control: no-store` in the existing `/bridge/hello` response construction paths: successful hello responses, controller-rendered hello errors, and the existing loopback-boundary rejection path used by hello requests.

This placement avoids introducing a new servlet filter while still covering all observable hello outcomes without modifying response bodies or statuses. It also keeps cache behavior out of domain service state and protocol payload logic.

**Alternative considered: Introduce a dedicated hello cache filter.** Rejected because the requested approach is to return the header from the response handling paths instead of adding a new HTTP filter.

**Alternative considered: Return `ResponseEntity` from the controller only.** Rejected because responses short-circuited by existing boundary checks would still require separate handling, which risks inconsistent coverage.

**Alternative considered: A global response advice.** MVC advice cannot reliably decorate responses completed before MVC handling, so it does not satisfy hello boundary-rejection coverage.

### Verify representative response paths

Extend the existing MVC tests to assert the exact header on a successful hello response and representative failure paths, including controller validation failure and loopback rejection. Also retain tests that unrelated endpoints do not receive the hello-specific policy.

This is sufficient because all hello response construction paths are explicitly covered; separate assertions for every existing hello validation branch would test branch combinatorics rather than the cache policy.

## Risks / Trade-offs

- [Risk] One hello response path could miss the header and regress compatibility. → Update each hello response construction path explicitly and test success plus representative failure outcomes.
- [Risk] Endpoint-agnostic error handling could accidentally apply the header beyond hello. → Keep header writes scoped to `/bridge/hello` handling paths and assert non-hello endpoints remain unchanged.
- [Risk] A downstream handler could overwrite `Cache-Control`. → Current handlers do not set this header; response tests guard the final wire value.

## Migration Plan

Deploy the adapter and tests together; no data, configuration, or protocol migration is required. Roll back by removing hello response-path header writes and their assertions. No neighboring component requires coordinated deployment.
