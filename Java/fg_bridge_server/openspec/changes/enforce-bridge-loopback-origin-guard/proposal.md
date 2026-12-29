# Proposal

## Why

The Java bridge currently accepts `/bridge/*` requests without enforcing the same loopback-origin boundary as the Python reference server. This leaves an externally visible protocol mismatch and weakens the bridge's intended local-only access posture.

## What Changes

- Add a bridge HTTP boundary check for all `/bridge/*` routes that matches the Python server behavior:
  - Require `Host` to exactly match `127.0.0.1:<listening-port>`.
  - Reject requests that include an `Origin` header.
  - Return HTTP 403 with `{"ok": false, "error": "Only direct loopback clients are accepted"}` when the check fails.
- Apply this boundary check before `/bridge/*` token/session endpoint processing so failures are deterministic and protocol-compatible.
- Add focused endpoint contract tests for acceptance and rejection cases, including ordering relative to token checks.

## Capabilities

### New Capabilities
- `bridge-loopback-boundary`: Defines the shared local loopback Host/Origin gate for all `/bridge/*` requests.

### Modified Capabilities
- `bridge-hello`: Clarify that successful hello processing is conditioned on passing the shared loopback boundary check.
- `bridge-guard`: Clarify that successful guard processing is conditioned on passing the shared loopback boundary check.

## Impact

- Affected code: inbound HTTP adapter/routing path for `/bridge/*`, bridge controller tests, and endpoint contract coverage.
- API/protocol impact: `/bridge/*` now deterministically rejects non-loopback or Origin-bearing requests with HTTP 403 before endpoint-specific processing.
- Dependencies/systems: no new external dependencies; behavior is aligned with Python `bridge.py` compatibility boundary for local transport security.
