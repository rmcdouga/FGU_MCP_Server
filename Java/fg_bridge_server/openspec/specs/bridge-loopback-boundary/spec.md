# bridge-loopback-boundary Specification

## Purpose

Defines the shared transport boundary that keeps bridge protocol endpoints local-only and aligned with the Python reference loopback guard behavior.

## Requirements

### Requirement: Bridge endpoints enforce direct loopback headers
The bridge server SHALL apply a shared HTTP boundary gate to every `/bridge/*` request that requires `Host` to exactly equal `127.0.0.1:<bridge-port>` and requires no `Origin` header.

#### Scenario: Non-loopback host is rejected
- **WHEN** a `/bridge/*` request carries a `Host` value other than `127.0.0.1:<bridge-port>`
- **THEN** the server returns HTTP 403 with `ok: false` and error `"Only direct loopback clients are accepted"`

#### Scenario: Origin header is rejected
- **WHEN** a `/bridge/*` request includes an `Origin` header
- **THEN** the server returns HTTP 403 with `ok: false` and error `"Only direct loopback clients are accepted"`

### Requirement: Loopback boundary runs before bridge endpoint processing
The bridge server SHALL evaluate the shared loopback boundary gate before endpoint-specific `/bridge/*` token/session/request-parameter processing.

#### Scenario: Boundary failure takes precedence over token validation
- **WHEN** a `/bridge/*` request fails loopback boundary validation and also carries an invalid token
- **THEN** the server returns the HTTP 403 loopback-boundary failure response and does not return a token-authentication failure for that request
