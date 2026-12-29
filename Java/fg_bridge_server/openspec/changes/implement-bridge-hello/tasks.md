# Tasks

## 1. Parameter and HTTP compatibility

- [ ] 1.1 Update `/bridge/hello` parameter handling so omitted `_fgmcp_req` is accepted, omitted `info` defaults to `{}`, and supplied parameter values are ignored where the Python contract requires; verify focused controller tests cover omitted optional parameters.
- [ ] 1.2 Normalize missing/mismatched token and missing/invalid session responses to Python-compatible HTTP 401/400 JSON errors; verify unit or WebMvc tests assert status and error text.
- [ ] 1.3 Replace Java missing-parameter assertions for `_fgmcp_req` and `info` with Python-compatible behavior; verify existing controller tests are updated without weakening required token/session coverage.

## 2. Info JSON object validation

- [ ] 2.1 Update `info` parsing so malformed JSON and any scalar or array are rejected as HTTP 400; verify parameterized controller tests cover malformed text, arrays, strings, booleans, numbers, and null.
- [ ] 2.2 Keep valid JSON objects and unknown object fields accepted without field-level validation; verify success tests include a representative object with ruleset, host, version, and campaign fields.
- [ ] 2.3 Preserve safe error handling and prevent `FgBridge` from being invoked for invalid `info`; verify mock interaction tests.

## 3. Session and context state

- [ ] 3.1 Store the validated `info` object as active bridge context and centralize Python-compatible session ID validation; verify unit tests cover valid and invalid session formats.
- [ ] 3.2 Reset session-specific transient state only when the session changes, and preserve state for repeated hello calls on the active session; verify state tests cover new-session and same-session paths.
- [ ] 3.3 Bind active context to session-specific state and preserve protocol epoch, success fields, and transport features; verify `FgBridge` unit tests assert the success JSON.

## 4. Recovery behavior

- [ ] 4.1 Implement `recover=1` handling after successful hello validation; mark pending work for the recovered session interrupted and clear incomplete uploads; verify focused state tests cover recovered pending work and no pending work.
- [ ] 4.2 Ensure invalid context or authentication failures do not trigger session reset or recovery cleanup; verify mock and state tests assert no mutation.

## 5. Integration verification

- [ ] 5.1 Run the focused `FgBridgeInControllerTest` and `FgBridgeTest` classes and verify they pass.
- [ ] 5.2 Run the complete `fg_bridge_server` Maven test suite and address failures caused by the hello compatibility change.
- [ ] 5.3 Validate the OpenSpec change and verify all tracked tasks are complete.

## Workflow follow-up

- Archive the change after implementation and project review are complete.
