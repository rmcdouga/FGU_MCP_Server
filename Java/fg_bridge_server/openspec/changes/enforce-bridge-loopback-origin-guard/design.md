# Design

## Context

See `proposal.md` for motivation. The Python reference (`bridge.py`) enforces a shared pre-route boundary for bridge traffic: `Host` must exactly match `127.0.0.1:<port>` and `Origin` must be absent. The Java bridge currently validates endpoint parameters and token/session semantics in controller/bridge code, but does not apply an equivalent shared transport boundary before endpoint logic.

Constraints:
- Keep externally observable bridge protocol behavior aligned with Python.
- Preserve existing token/session/info validation semantics for valid loopback requests.
- Return stable malformed-input behavior at the HTTP boundary (403 JSON failure) without leaking sensitive details.

## Goals / Non-Goals

**Goals:**
- Add a single shared HTTP gate for all `/bridge/*` requests.
- Enforce `Host` exact loopback-port match and reject any `Origin` header.
- Run this gate before endpoint-specific processing so failure ordering matches Python behavior.
- Keep success/error payload shape for this gate consistent with Python (`ok: false`, fixed error text).

**Non-Goals:**
- Changing `/api/*` endpoint behavior.
- Reworking token/session validation internals in `FgBridge`/`FgServerState`.
- Changing bridge state, session lifecycle, epoch behavior, or concurrency rules beyond early request rejection.

## Decisions

1. **Introduce a dedicated web boundary component (filter or interceptor) scoped to `/bridge/*`.**
   - **Rationale:** Centralizes boundary behavior and guarantees coverage for current and future bridge endpoints without duplicating checks per controller method.
   - **Alternative considered:** Add checks inside each controller handler. Rejected because it is easy to miss routes and does not guarantee consistent pre-processing order.

2. **Use runtime local port to validate `Host` as `127.0.0.1:<port>` exactly.**
   - **Rationale:** Mirrors Python parity behavior and prevents acceptance of alternate host forms (`localhost`, custom hostnames, proxy-rewritten values).
   - **Alternative considered:** Accept broader loopback aliases. Rejected because it diverges from reference behavior and weakens strict compatibility.

3. **Reject if `Origin` header is present, regardless of value.**
   - **Rationale:** Matches Python bridge guard semantics and blocks browser-style cross-origin contexts from bridge transport.
   - **Alternative considered:** Allow `Origin: http://127.0.0.1:<port>`. Rejected because Python bridge guard does not allow any `Origin`.

4. **Return HTTP 403 with the fixed JSON error payload and skip downstream auth/handler logic.**
   - **Rationale:** Preserves deterministic, protocol-visible failure behavior and explicit boundary enforcement.
   - **Alternative considered:** Return Spring default 403 page/body. Rejected due to protocol incompatibility and inconsistent client handling.

## Risks / Trade-offs

- **[Risk] Strict Host matching may reject requests from tooling that uses `localhost` instead of `127.0.0.1`** → **Mitigation:** Keep behavior explicitly documented as compatibility-driven; include contract tests to prevent accidental drift.
- **[Risk] New bridge routes added later could bypass checks if not under `/bridge/*`** → **Mitigation:** Scope filter mapping by bridge path prefix and add tests that assert gate behavior on multiple bridge endpoints.
- **[Trade-off] Early rejection masks later token/session errors on the same request** → **Mitigation:** This is intentional and specified as required failure ordering parity.

## Migration Plan

1. Add shared `/bridge/*` boundary component and standardized 403 JSON response path.
2. Add/extend HTTP tests to verify accept/reject matrix and precedence over token validation.
3. Roll out with no data migration; rollback by removing/disable boundary component.

## Open Questions

None.
