# bridge-hello Specification

## Purpose

Defines the externally observable `/bridge/hello` compatibility contract for Java bridge session establishment and `info` context handling.

## Requirements

### Requirement: Hello request authenticates token and session
The bridge server SHALL authenticate `/bridge/hello` requests using the configured pairing token and SHALL validate the requested session before establishing or changing active bridge state.

#### Scenario: Missing or mismatched token
- **WHEN** a `/bridge/hello` request has no token or a token that does not match the configured pairing token
- **THEN** the server returns HTTP 401 with `ok: false` and `error: "Invalid pairing token"`

#### Scenario: Missing or invalid session
- **WHEN** a `/bridge/hello` request has no session or a session that is not valid for the active bridge
- **THEN** the server returns HTTP 400 with `ok: false` and `error: "Invalid session or context"`

### Requirement: Hello request handles optional info JSON object
The bridge server SHALL treat omitted `info` as an empty JSON object, SHALL parse provided `info` JSON, and SHALL accept only a JSON object.

#### Scenario: Missing info
- **WHEN** a `/bridge/hello` request omits `info`
- **THEN** the server uses `{}` as the bridge context and continues session establishment

#### Scenario: Valid info object
- **WHEN** `info` contains a well-formed JSON object
- **THEN** the server uses that object as the active bridge context

#### Scenario: Malformed or non-object info
- **WHEN** `info` is malformed JSON or JSON that is not an object
- **THEN** the server returns HTTP 400 with `ok: false` and an error identifying invalid `info`

### Requirement: Hello request ignores optional request identifier
The `_fgmcp_req` parameter SHALL be optional and SHALL NOT affect `/bridge/hello` authentication or success response.

#### Scenario: Request identifier omitted
- **WHEN** `/bridge/hello` is called without `_fgmcp_req`
- **THEN** session and `info` handling proceed normally

#### Scenario: Request identifier supplied
- **WHEN** `_fgmcp_req` is supplied with any value
- **THEN** the server ignores that value when establishing the session

### Requirement: Hello establishes and preserves active context
When the session changes, the bridge server SHALL store the validated `info` object as active bridge context and reset session-specific transient state. Repeated hello calls for the same active session SHALL preserve that session's context and state.

#### Scenario: New session
- **WHEN** `/bridge/hello` establishes a session that differs from the active session
- **THEN** the server stores the `info` object, binds it to session-specific state, clears prior session transient state, and returns success

#### Scenario: Same session
- **WHEN** `/bridge/hello` is called again with the active session
- **THEN** the server updates the last-seen state and does not replay session-change cleanup

### Requirement: Hello returns protocol success response
A valid `/bridge/hello` request SHALL return HTTP 200 with protocol 2, the current server epoch, and transport feature indicators.

#### Scenario: Successful hello
- **WHEN** `/bridge/hello` receives valid token, session, and `info` context
- **THEN** the server returns `ok: true`, protocol `2`, `server_epoch`, and transport features including `guard: true` and `diagnostics: true`

### Requirement: Hello processing requires passing loopback boundary
The bridge server SHALL evaluate `/bridge/hello` only after the shared `/bridge/*` loopback boundary check passes.

#### Scenario: Hello is rejected by loopback boundary before endpoint processing
- **WHEN** `/bridge/hello` request headers violate the shared loopback boundary rules
- **THEN** the server returns the shared HTTP 403 loopback-boundary failure response and does not proceed to hello token/session/info handling
