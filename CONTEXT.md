Java Engineering Context

This repository uses Java 25 and Maven. Apply these rules to Java source, tests,
build configuration, and infrastructure code unless a more specific
CONTEXT.md exists in a subcontext.

Architecture

Use hexagonal architecture with package-by-bounded-context boundaries.
Organize code beneath each bounded context as:
domain: entities, value objects, domain exceptions, and domain services.
application: use-case orchestration and application services.
ports: incoming and outgoing port interfaces.
adapters: infrastructure implementations of ports.
The dependency direction is strictly inward:
domain depends on no framework or I/O packages.
application depends only on domain and ports.
adapters implement ports and may depend on frameworks and infrastructure.
Name one-operation incoming ports as *UseCase; name outgoing ports as
  *Gateway or *Repository.
Keep Spring annotations, JPA entities, HTTP types, persistence types, and
  Jackson types outside the domain.
Use constructor injection. Put Spring components and @Configuration classes
  in adapters or infrastructure, not in domain code.
Enforce package and dependency boundaries with ArchUnit tests.
When extending or refactoring a module, preserve current bounded-context
  boundaries. Reopening an architectural decision requires an ADR.

Java conventions

Use Java 25 stable language features where they improve clarity:
  records, sealed types, pattern matching, switch expressions, and virtual
  threads.
Prefer virtual threads for I/O-bound work. Use explicitly bounded executors
  for CPU-bound work. Do not mix competing thread-pool models casually.
Follow SOLID and single-responsibility principles.
Use PascalCase for types and lowerCamelCase for members and methods.
Name types and methods descriptively and avoid redundant type prefixes.
Prefer small, cohesive classes and methods.
Prefer final fields and classes where practical. Use records for immutable
  data carriers.
Do not expose mutable collections. Return unmodifiable collections or views.
  Use streams for transformations and loops for complex mutations.
Use Optional for absent return values. Do not use null to represent normal
  optional data.
Rich domain types validate themselves and enforce their invariants. Use Bean
  Validation at adapter boundaries; do not annotate domain entities with
  validation or persistence frameworks.
Use unchecked domain exceptions. Translate application/domain failures to
  RFC 9457 Problem Details in HTTP adapters.
Use UTC Instant for persistence and events. Use ZonedDateTime only for
  local presentation. Prefer UUID or ULID for domain identifiers.
Prefer JDK and Spring capabilities before adding a third-party dependency.
  Add dependencies only for a clear gap and update versions deliberately.
Javadoc public library APIs. Use README and ADR documentation for
  cross-cutting behavior and architecture decisions. Comment only non-obvious
  invariants or implementation reasoning.

Maven and build rules

Use Maven with the Maven Wrapper.
Use Surefire for unit tests. Run integration tests in the regular test phase;
  use Failsafe only if project-specific separation requires it.
Use JaCoCo with repository build gates of at least 80% line coverage and
  80% branch coverage.
Use Maven Enforcer to enforce the supported Java and Maven versions and
  dependency convergence.
Use Maven dependency management or a parent BOM for consistent versions.
Keep build-breaking compiler warnings and test failures as release blockers.
Style checks are warnings rather than build-breaking gates. Preserve
  consistent formatting and imports, and avoid wildcard imports.
Run the smallest Maven command that verifies a change, then broaden to the
  relevant module or full build when the change is cross-cutting.

Spring and configuration

Spring Boot is the preferred application framework.
Use constructor injection.
Put @ConfigurationProperties in infrastructure/configuration packages.
  Provide defaults in application.yml.
Never commit secrets. Read deployment secrets from environment variables or
  the deployment secret provider.
Use Spring Security 6+ with SecurityFilterChain and least-privilege
  authorization. Prefer policy- or method-based authorization over broad role
  checks.
Use Spring Boot Logback defaults with SLF4J parameterized logging.

API, DTO, and serialization

For HTTP APIs, use versioned resource paths such as /api/v1/{resource}.
Use resource nouns, standard HTTP status codes, and RFC 9457 Problem Details.
Require OpenAPI documentation for public HTTP APIs.
Keep records for API DTOs and MapStruct as the preferred explicit mapper.
Never expose JPA entities or domain objects directly across application or
  HTTP boundaries.
Keep Jackson annotations in DTO/adapter types. Domain objects and entities
  must have no serialization annotations.
Translate exceptions and persistence failures only at adapter boundaries.

Persistence and transactions

Separate JPA entities from domain types.
Put JPA entities and explicit mappers in infrastructure/adapters.
Application use cases own transaction boundaries and keep infrastructure
  repositories transaction-agnostic.
Use Flyway for relational schema migrations.
Treat migration-first schema changes as mandatory. Do not use JPA
  ddl-auto to manage deployed schemas.
Use records for immutable read models and DTOs where they preserve clarity.

Testing

Use JUnit 5 and package-aligned test packages.
Write behavior-oriented tests with given/when/then method names or sections.
Use AssertJ assertions. Use Mockito only at system boundaries or for
  collaborators that are impractical to construct.
Keep unit tests isolated. Add integration and contract tests for real adapter
  behavior.
Use Spring test slices rather than a full application context when a slice is
  sufficient.
Use Testcontainers for real databases and brokers. Use contract tests for
  external APIs.
Test domain invariants, port behavior, adapter mappings, HTTP error
  translation, persistence migrations, and security boundaries.
Add or update focused tests for every behavior change and regression fix.

Change and review policy

Implement repository conventions rather than introducing a competing style.
Keep changes narrow and preserve public APIs unless the task explicitly
  requires an incompatible change.
Surface conflicts between this document, an ADR, framework constraints, or
  existing behavior rather than silently overriding them.
Document cross-cutting architectural decisions in docs/adr/.
Verify the change with the smallest relevant Maven command. Expand verification
  for cross-module or infrastructure changes.
