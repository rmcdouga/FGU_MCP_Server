# Spec Delta

## ADDED Requirements

### Requirement: Hello processing requires passing loopback boundary
The bridge server SHALL evaluate `/bridge/hello` only after the shared `/bridge/*` loopback boundary check passes.

#### Scenario: Hello is rejected by loopback boundary before endpoint processing
- **WHEN** `/bridge/hello` request headers violate the shared loopback boundary rules
- **THEN** the server returns the shared HTTP 403 loopback-boundary failure response and does not proceed to hello token/session/info handling
