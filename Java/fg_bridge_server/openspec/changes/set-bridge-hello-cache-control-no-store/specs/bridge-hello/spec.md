# Spec Delta

## ADDED Requirements

### Requirement: Hello responses prohibit storage
The bridge server SHALL include `Cache-Control: no-store` on every HTTP response produced for a `/bridge/hello` GET request, while preserving the response status and body required by the applicable success or failure behavior.

#### Scenario: Successful hello response
- **WHEN** a `/bridge/hello` request passes validation and returns its protocol success payload
- **THEN** the response includes `Cache-Control: no-store`

#### Scenario: Rejected hello response
- **WHEN** a `/bridge/hello` request is rejected by authentication, input validation, or the loopback boundary
- **THEN** the rejection response includes `Cache-Control: no-store` and preserves its existing status and body
