# Proposal

## Why

`/bridge/hello` establishes session-sensitive bridge state, but its Java HTTP response currently has no explicit cache prohibition. The Python reference returns `Cache-Control: no-store`, so this gap can cause the Java implementation to behave incompatibly with clients or intermediaries that cache the response.

## What Changes

- Require every response to a `/bridge/hello` request to include `Cache-Control: no-store` by setting the header in hello response handling paths.
- Preserve the existing status codes and response bodies for successful and rejected hello requests.
- Add controller-level tests that verify the header on successful and failure responses without changing unrelated bridge endpoints.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `bridge-hello`: Extend the endpoint's externally observable HTTP response contract to prohibit storage of hello responses.

## Impact

- Affected Java adapter: hello response construction paths for `/bridge/hello` success and error responses, including pre-controller rejection responses.
- Affected tests: `/bridge/hello` MVC tests covering success and error paths.
- Protocol compatibility: aligns the Java bridge with the Python reference's `Cache-Control: no-store` behavior.
- Security and failure behavior: no payload, status, authentication, validation, state transition, or logging behavior changes.
- Out of scope: cache headers for unrelated bridge endpoints and any coordinated work in Fantasy Grounds or the Python bridge.
