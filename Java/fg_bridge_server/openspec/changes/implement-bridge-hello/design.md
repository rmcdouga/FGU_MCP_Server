# Design

## Context

The Java bridge controller currently requires `info` and `_fgmcp_req`, while the Python reference treats `_fgmcp_req` as optional/unused and omits `info` as `{}`. See `proposal.md` for motivation and `specs/bridge-hello/spec.md` for the behavior contract.

## Goals / Non-Goals

**Goals:**
- Match Python `/bridge/hello` parameter compatibility.
- Validate `info` at the HTTP boundary and keep context state synchronized with the active session.
- Preserve protocol 2 responses and recovery behavior.
- Add deterministic HTTP and use-case tests.

**Non-Goals:**
- Implementing other bridge endpoints.
- Changing the Python reference implementation.
- Exposing campaign, ruleset, or DM internals beyond the bridge protocol state already required.

## Decisions

### Normalize parameters at the HTTP boundary
The controller SHALL default omitted `info` to `{}` and SHALL pass `_fgmcp_req` only as an optional, unused value. Missing or mismatched `token` and missing or invalid `session` SHALL be handled before bridge context mutation.

Alternatives considered:
- Keep Java missing-parameter validation: rejected because it differs from Python compatibility behavior.
- Parse `info` inside `FgBridge` only: rejected because HTTP controllers need the same malformed-input HTTP mapping and use-case unit tests would be less isolated.

### Parse and validate info as a JSON object
Use Jackson to parse `info`; a parsed `null`, scalar, or array SHALL be rejected. Parsing failures SHALL be translated to HTTP 400 with `ok: false` and an invalid-info error.

Alternatives considered:
- Deserialize directly to `HelloRequest`: rejected because it would validate fields beyond the object requirement and potentially reject unknown-but-valid context fields.
- Accept arbitrary JSON values: rejected because both the Python broker and proposal require a dict/object.

### Store context only after session validation
After token and session validation, compare the requested session with active session state. On a session change, store the parsed context, reset transient session state, and bind session-specific state. Repeated calls for the active session SHALL update last-seen/recovery state without replaying session-change cleanup.

Alternatives considered:
- Store context before authentication: rejected because invalid requests must not mutate active state.
- Always reset state on hello: rejected because it would discard same-session state unexpectedly.

### Preserve epoch and protocol fields
Hello success SHALL continue to return protocol 2 and the existing stable server epoch. Epoch changes only occur with server restart; hello SHALL not create a new epoch.

### Implement recovery deterministically
When `recover=1`, mark pending work for the recovered session as interrupted and clear incomplete uploads. This SHALL happen only after successful authentication, session, and context validation.

## Risks / Trade-offs

- **Python and Java session ID rules may drift** -> Mitigation: centralize and test a single Java session-ID validator that matches `^[A-Za-z0-9_-]{1,100}$`.
- **Invalid context could partially mutate state** -> Mitigation: parse and validate before token/session state transition and context storage.
- **DM/session state types do not yet exist in Java** -> Mitigation: add the smallest state fields necessary for active context and session-change reset, then extend DM state in the implementation change if an existing module is introduced.
- **Different missing-token errors** -> Mitigation: normalize the HTTP 401 response to Python-compatible `Invalid pairing token`.

## Migration Plan

Deploy the Java change with protocol-compatible request handling. Existing clients that send valid objects and session IDs remain compatible. Clients relying on Java's missing-`info` or missing-`_fgmcp_req` rejection will now receive success with `{}` or an ignored identifier.
