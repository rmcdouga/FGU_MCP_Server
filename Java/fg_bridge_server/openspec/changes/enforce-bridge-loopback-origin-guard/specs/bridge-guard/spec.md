# Spec Delta

## ADDED Requirements

### Requirement: Guard processing requires passing loopback boundary
The bridge server SHALL evaluate `/bridge/guard` only after the shared `/bridge/*` loopback boundary check passes.

#### Scenario: Guard is rejected by loopback boundary before endpoint processing
- **WHEN** `/bridge/guard` request headers violate the shared loopback boundary rules
- **THEN** the server returns the shared HTTP 403 loopback-boundary failure response and does not proceed to guard token/session/parameter handling
