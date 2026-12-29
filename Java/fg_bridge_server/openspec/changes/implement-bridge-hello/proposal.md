# Proposal

## Why

The Java bridge server exposes `/bridge/hello`, but its implementation and proposal do not fully define compatibility with the Python reference broker's handling of the `info` JSON object. The request must validate and preserve this object while establishing session and DM state consistently.

## What Changes

- Use the Python reference implementation as the behavioral authority whenever existing Java parameter handling differs.
- Preserve Python `/bridge/hello` parameter behavior:
  - `token` is authenticated by the bridge HTTP boundary; missing or mismatched tokens return HTTP 401 with `Invalid pairing token`.
  - `session` must match the valid bridge session format; missing or invalid sessions return HTTP 400 with `Invalid session or context`.
  - `_fgmcp_req` is optional and ignored; its absence or value does not alter the success response.
  - `info` is optional at the Python HTTP boundary and defaults to `{}` when omitted.
- Parse `info` as JSON and accept only a JSON object. Reject malformed JSON and any JSON scalar or array with HTTP 400 and `{"ok": false, "error": "..."}`.
- Store the validated object as the active bridge context when the session changes.
- Bind the new session and context to the DM state, including campaign and ruleset context used to initialize DM campaign state.
- Preserve the active context for repeated `/bridge/hello` calls on the same session.
- Retain the existing successful response shape, including protocol 2, the current server epoch, DM state, and transport features.
- When `recover=1` is present, mark pending jobs for the recovered session as interrupted and clear incomplete uploads. This behavior is independent of `info` validation.

## Capabilities

### New Capabilities
- `bridge-hello`: HTTP bridge session establishment, `info` JSON-object validation, context persistence, DM binding, and reconnect/recovery behavior.

### Modified Capabilities
- None.

## Impact

- Affects `FgBridgeInController`, `FgBridge`, `FgServerState`, and DM/session state initialization.
- Uses Jackson JSON parsing at the HTTP/bridge boundary; malformed input must be translated into safe HTTP 400 failures.
- Protocol compatibility depends on preserving the existing session, epoch, and transport response fields.
- Security impact is limited to rejecting malformed context and avoiding cross-session state reuse.
- Coordinated work is limited to the Java bridge server; no external protocol or extension change is required.
