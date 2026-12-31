# Tasks

## 1. Endpoint Cache Policy

- [ ] 1.1 Update `/bridge/hello` success response handling to return `Cache-Control: no-store`, and verify a successful hello response preserves existing status/body while including the header
- [ ] 1.2 Update hello error response handling paths (controller validation/auth failures and loopback-boundary rejection) to return `Cache-Control: no-store`, and verify representative failure responses preserve existing status/body while including the header

## 2. Hello Response Contract Tests

- [ ] 2.1 Update the successful `/bridge/hello` MVC test to assert the exact `Cache-Control: no-store` response header while preserving the existing status, body, and service interaction
- [ ] 2.2 Add assertions for controller-rendered hello failures (invalid token, invalid session, or invalid `info`) and verify their existing status and body remain unchanged with `Cache-Control: no-store`
- [ ] 2.3 Assert unrelated `/bridge/*` responses do not receive the hello-specific cache header, and verify the focused controller test suite passes

## 3. Verification

- [ ] 3.1 Run the full `fg_bridge_server` Maven test suite and verify all protocol and regression tests pass
- [ ] 3.2 Run strict OpenSpec validation for the change and verify the delta artifacts satisfy the configured schema
