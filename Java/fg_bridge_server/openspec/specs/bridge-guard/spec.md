# bridge-guard Specification

## Purpose

Define the `/bridge/guard` protocol contract for the Java bridge server so clients receive consistent compatibility behavior for validation, heartbeat, and error responses.

## Requirements

### Requirement: Guard endpoint requires bridge query inputs
The bridge server SHALL require `token`, `session`, `_fgmcp_req`, and `ai_after` query parameters for `/bridge/guard` calls, and SHALL reject requests with missing required parameters.

#### Scenario: Missing required parameter
- **WHEN** a `/bridge/guard` request omits any required query parameter
- **THEN** the server returns HTTP 400 with `ok: false` and an `error` message identifying the missing parameter for the guard request

### Requirement: Guard endpoint validates token and session state
Before returning guard success, the bridge server SHALL validate token and session state using the same validation boundary used by other authenticated bridge calls.

#### Scenario: Invalid guard token
- **WHEN** a `/bridge/guard` request contains a token that does not match configured server token state
- **THEN** the server returns an authorization failure response and does not return guard success data

#### Scenario: Invalid guard session
- **WHEN** a `/bridge/guard` request contains a session value that violates active bridge session constraints
- **THEN** the server returns a failure response and does not return guard success data

### Requirement: Guard endpoint returns server epoch heartbeat
For a valid `/bridge/guard` request, the bridge server SHALL return a successful JSON response with `ok: true` and `server_epoch` equal to the current bridge server epoch value.

#### Scenario: Successful guard heartbeat response
- **WHEN** `/bridge/guard` is called with all required parameters and valid token/session context
- **THEN** the server returns HTTP 200 with a JSON body containing `ok: true` and `server_epoch`

### Requirement: Guard processing requires passing loopback boundary
The bridge server SHALL evaluate `/bridge/guard` only after the shared `/bridge/*` loopback boundary check passes.

#### Scenario: Guard is rejected by loopback boundary before endpoint processing
- **WHEN** `/bridge/guard` request headers violate the shared loopback boundary rules
- **THEN** the server returns the shared HTTP 403 loopback-boundary failure response and does not proceed to guard token/session/parameter handling
