# Tasks

## 1. Add shared `/bridge/*` loopback boundary gate

- [ ] 1.1 Add a web boundary component scoped to `/bridge/*` that enforces `Host == 127.0.0.1:<local-port>` and rejects any `Origin` header, then verify targeted web tests assert HTTP 403 with `{"ok": false, "error": "Only direct loopback clients are accepted"}` on violations.
- [ ] 1.2 Ensure boundary validation executes before endpoint-specific token/session checks, then verify with a request that has both boundary and token failures and confirms the boundary 403 response is returned.

## 2. Extend bridge endpoint contract tests

- [ ] 2.1 Add `/bridge/hello` HTTP tests for accepted direct loopback requests and rejected Host/Origin variants, then verify test cases pass in `FgBridgeInControllerTest`.
- [ ] 2.2 Add `/bridge/guard` HTTP tests for the same Host/Origin acceptance/rejection matrix, then verify test cases pass in `FgBridgeInControllerTest`.
- [ ] 2.3 Add at least one additional `/bridge/*` endpoint test (for example `/bridge/poll`) confirming the shared boundary applies beyond hello/guard, then verify the endpoint returns boundary 403 before handler-specific validation.

## 3. Preserve protocol compatibility documentation and validate planning artifacts

- [ ] 3.1 Confirm specs and implementation comments/documentation align on strict Python parity (`Host` exact loopback-port match, `Origin` absent), then verify `openspec validate --change enforce-bridge-loopback-origin-guard --strict` passes.

## Workflow follow-up

- Run implementation from these tasks after leaving Explore mode.
- Archive the change after review and successful verification.
