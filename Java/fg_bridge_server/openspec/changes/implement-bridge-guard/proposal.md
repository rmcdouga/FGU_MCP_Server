# Proposal

## Why

`/bridge/guard` is already exposed in the Spring controller, but the core bridge implementation still throws `UnsupportedOperationException`. Implementing this call now removes a runtime protocol gap and advances parity with the expected Fantasy Grounds bridge behavior after `/bridge/hello`.

## What Changes

- Implement `/bridge/guard` behavior in `FgBridge.guard(...)` so valid requests return a successful guard response rather than throwing.
- Preserve request-shape compatibility for `token`, `session`, `_fgmcp_req`, and `ai_after` query parameters.
- Preserve and validate token/session checks via existing server state validation flow before returning guard success.
- Define and lock the `/bridge/guard` success and error contract in spec and tests, including malformed-input and invalid-token behavior.
- Document any deliberate divergence from the Python reference behavior if discovered during implementation validation.

## Capabilities

### New Capabilities
- `bridge-guard`: Defines externally observable behavior for `/bridge/guard`, including required inputs, success payload, and failure semantics.

### Modified Capabilities
- None.

## Impact

- Affected API: `GET /bridge/guard`.
- Affected code: `fg_server/adapters/FgBridgeInController`, `fg_server/FgBridge`, and guard-related tests in `fg_bridge_server`.
- Neighboring impact: No required interface change to other bridge endpoints (`poll`, `tick`, `upload`), but shared token/session validation and server epoch behavior are relied upon.
