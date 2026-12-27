# Tasks

## 1. Guard endpoint behavior implementation

- [ ] 1.1 Implement `FgBridge.guard(...)` to validate token/session via `FgServerState.validateIncomingRequest(...)` and verify by adding/updating a unit test that fails if validation is bypassed.
- [ ] 1.2 Add a typed guard success response model with `ok` and `server_epoch` serialized by `JsonMapper`, and verify with a unit assertion on serialized field names and values.

## 2. HTTP contract and failure-path coverage

- [ ] 2.1 Update/confirm `FgBridgeInControllerTest` guard happy-path behavior and verify `/bridge/guard` returns the expected JSON for valid parameters.
- [ ] 2.2 Update/confirm controller missing-parameter tests for `token`, `session`, `_fgmcp_req`, and `ai_after`, and verify each returns HTTP 400 with `ok: false`.
- [ ] 2.3 Add/confirm invalid-token and stale/invalid-session guard-path tests at controller or integration level, and verify failures return non-success responses.

## 3. Integration-level protocol verification

- [ ] 3.1 Enable and complete `FgServerIT.testGuard` and verify HTTP 200 success contains `ok: true` and `server_epoch` matching server state.
- [ ] 3.2 Add an integration assertion that guard failures do not return success payloads, and verify via targeted `fg_bridge_server` test execution.

## Workflow follow-up

- Archive the change after review and implementation completion.
- Verify archived specs reflect this capability in `openspec/specs/bridge-guard/spec.md`.
