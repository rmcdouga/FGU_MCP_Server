---
name: java-conventions
description: "Java and Spring Boot code conventions: modern Java 25 syntax, naming, methods, streams, collections, exceptions, SLF4J logging, constructor dependency injection, visibility, and testing. Use when writing, reviewing, or refactoring Java in this project."
---

# Java Conventions (Spring Boot)

How Rob writes Java 25 on Spring Boot. Apply these when writing, reviewing, or
refactoring Java in this repository.

## Scope
- Language-level style plus common Spring Boot idioms. This is the general convention
  set; it is repo-agnostic by design.
- It does NOT cover repo-specific architecture (module boundaries, which class owns
  which responsibility). Those rules live in the repo's `AGENTS.md`.
- A more specific instruction always wins: an explicit request, the repo `AGENTS.md`,
  or a more specific skill overrides a rule here.
- This is a working baseline. Refine it as the team agrees on conventions.

## Java version and syntax
- Target Java 27; assume all features are GA. Use preview flags.
- Use modern syntax naturally: `var`, records, sealed types, pattern matching, text
  blocks, switch expressions.
- Use `var` for locals when the type is obvious from the right-hand side.
- Prefer switch expressions with arrow syntax over `case:` with `break`.
- When branching on a value with a finite, known set of options—such as an enum, sealed type, or documented string/int domain—use a `switch`, not an `if`/`else` chain or ternary expression. Use a switch expression when selecting a value and an arrow-style switch statement when performing side effects. Explicitly enumerate every valid option and use `default` to throw a specific `IllegalArgumentException` or `IllegalStateException` for unexpected values. Continue using `if` for open-ended predicates, ranges, null checks, and independent boolean conditions; do not switch on `boolean`.
- Use pattern matching for `instanceof` (no separate cast) and in `switch` for type dispatch.
- Use the diamond operator `<>`. Never use raw generic types; always parameterize.
- Prefer domain types over primitives and strings: `Path` over `String`, `URI` over
  `String`, `Duration` over `long`, `Instant`/`LocalDate` over `Date`.
- Favor the standard library (`java.util`, `java.nio.file`, `java.time`, `java.net.http`)
  over hand-rolled equivalents.

## Dependency injection (Spring)
- Use constructor injection. It makes dependencies explicit, lets you mark them `final`,
  and lets tests construct the class with plain `new`, no container required.
- Mark injected dependencies `final`.
- A class with a single constructor needs no `@Autowired`; Spring injects it.
- Do not use field injection (`@Autowired` on a field) or setter injection unless a
  framework genuinely requires it.
- No mutable static state.

## Visibility and modifiers
- Default to the most restrictive access that works: `private` fields and helper methods,
  package-private only with a concrete reason, `public` only for the intended API.
- Test through the public API. Do not widen visibility just to reach internals from a
  test. If an internal is genuinely hard to test, treat that as a design signal. When you
  must, relax a single member to package-private and mark it (`@VisibleForTesting` or a
  short comment) as a deliberate exception.
- Prefer `final` for fields that are set once (injected collaborators, immutable state).

## Types and classes
- Use records for value types and data carriers.
- A value with an invariant, a unit, or behavior of its own is a record that guards it
  in a compact constructor, such as `Iban` or `Money`. Never wrap a value that has
  none of these.
- Use sealed interfaces or classes for closed hierarchies; they pair with pattern matching.
- Create an interface only when there are multiple implementations, a real strategy
  seam, or a port in a ports-and-adapters architecture. Reject other
  single-implementation interfaces.
- Favor composition over inheritance.
- Prefer static factory methods (`of`, `from`) over passing `null` to a constructor.
- Avoid anonymous inner classes; extract them into named, testable types (for example a
  Spring `@Component` or a `@Bean` method).
- Add a class only when it reduces complexity or improves readability.

## Naming
- Name types after their responsibility, not a technical layer.
- Reserve Spring stereotype suffixes for the role they name: `Controller` for web
  endpoints, `Repository` for data access, and `Configuration` for config classes.
- Avoid suffixes that hide responsibility: `*Impl`, `*Service`, `*Manager`, `*Creator`,
  `*Util`, and `*Helper`.
- Reserve pattern-specific suffixes for types that actually fulfill that role:
  `Factory` for actual factories and `Builder` for classes with method chaining.
- Prefer record-style accessors without the `get` prefix (`configuration()` not
  `getConfiguration()`), but keep JavaBean getters where serialization expects them
  (for example Jackson-bound types).

## Methods and lambdas
- Keep methods short, cohesive, and named for intent.
- No multi-statement lambdas; extract to a well-named method and use a method reference.
- Prefer method references over equivalent lambdas.
- Split a `.filter()` with multiple `&&`/`||` into chained `.filter()` calls, or extract a
  named predicate method.
- Extract non-trivial calculations and boolean conditions into named methods so call
  sites read as intent.
- Use guard clauses (early return) over deeply nested `if`/`else`.
- Prefer composable, expression-oriented validation: validators and assertion helpers should accept the value and return that same value, or a normalized value, so validated arguments can flow directly into the next call. Use a lazily supplied exception where different failure types or messages are required. Prefer this style to separate validation `if` blocks that only validate and throw, keeping the caller's control flow linear and readable.
- Do not write empty pass-through delegate methods.

## Streams and collections
- Prefer the Stream API over imperative `for` loops, and terminal operations that return
  a value over `forEach`.
- Return a value from a stream rather than mutating an output parameter inside `forEach`.
- Prefer `Stream.of(...)` over `Arrays.stream(...)` for known elements.
- Prefer `.toList()` over `.collect(Collectors.toList())`.
- Prefer `List.of()`, `Set.of()`, `Map.of()` for small immutable collections.
- Prefer `Stream.gather(...)` with a `Gatherer` over a custom `Spliterator` or stateful
  `forEach` when a transformation retains state across elements or flushes a remainder.
- Return empty collections, never `null`. Never put `null` into a collection.
- Use named intermediate variables when a chain becomes hard to read.
- For finite rule sets (for example validation), prefer a data table you stream over,
  not a long `if`/`else` ladder.

## Code style
- KISS and YAGNI. Implement the simplest thing that works; ask before adding speculative
  abstraction.
- regenerate, don't extend: no extension point, optional parameter, flag, configuration option, or abstraction for a case no requirement states; when a
  requirement changes, rewrite the code to state the new behavior instead of adding a parameter, flag, or hook that serves the old and the new — rewriting is cheaper than carrying an unused variation point
- Declare and initialize a local in one statement; never split them. A split makes the
  variable mutable (Effective Java item 17), defeats `var` type inference, and invites a
  read before assignment. When the value depends on branching, extract a method (or
  static factory) that returns it; when it comes from a fallible operation, let that
  operation throw and map the failure at the edge (see Exceptions).
- When approaches tie, choose fewer lines; but prefer several simple lines over one dense
  line.
- Use text blocks for all multiline content, including JSON, SQL, HTML, help text, and
  templates. Do not use `+`-concatenation or embedded `\n` escapes; prefer
  `"...".formatted(...)` over `String.format(...)`.
- Prefer imports over fully qualified class names, remove unused imports, and do not put
  blank lines between imports.
- Prefer `Files.readString`/`writeString`/`lines` over manual reader and writer boilerplate.
- Prefer try-with-resources over a manual `close()` on any `AutoCloseable`.
- Prefer enums over magic strings for finite, well-defined sets.
- Extract repeated literals into named constants. Prefer character literals and named
  constants over raw numeric literals.
- Name a business value after the rule it states and give it the type that carries its
  unit, such as `PAYMENT_TERM = Duration.ofDays(30)`, rather than inlining `30`.
- Inline a variable that is assigned and used only once on the next line. Name an
  intermediate only when a nested chain becomes hard to read or when the name states a
  domain concept that the expression does not.
- Use `Optional` as a return type only when absence is meaningful; never as a parameter type.
- Separate side effects from conditions: perform the work first, then branch on the
  result, keeping the `if` a pure decision.
- Prefer using classes from java.util.concurrent.atomic over using the volatile keyword.

## JSON and Jackson (Spring)
- Use the Spring-managed `JsonMapper` (inject it) instead of `ObjectMapper` in
  application code.
- Bind JSON to records or typed classes. Avoid ad-hoc tree walking such as
  `JsonNode.fields()` where a typed binding or a documented Jackson API does the job.

## Exceptions
- Prefer unchecked over checked exceptions.
- Never throw raw `Exception` or `RuntimeException`; throw a specific type.
- Never catch broad `Exception` or `Throwable` to swallow problems. Catch the specific
  type you can handle, then log with context or rethrow wrapped.
- Catch at the edges: `catch` clauses belong at the end of the enclosing method (or in a
  dedicated handler), never interleaved with the main logic. A try/catch wrapped around
  one statement mid-flow is a smell — it usually forces a declaration/initialization
  split and buries the happy path; know which specific exception each failure produces
  and map it to its response in one place.
- Do not `throw e` to rethrow unchanged when it adds nothing.
- Use `_` for an unused catch parameter.
- Add a custom exception only when it meaningfully improves clarity or handling.

## Logging
- Use SLF4J (`org.slf4j.Logger` via `LoggerFactory`) so the backend stays swappable under
  Spring Boot. Never use `System.out`/`System.err`, `java.util.logging`, or `System.Logger`.
- Name the logger `log` and declare it `private static final`.
- Use parameterized messages (`log.info("loaded {} forms", count)`), not string concatenation.

## HTTP client
- For outbound HTTP in a Spring app, prefer Spring's `RestClient` (or `WebClient` for
  reactive code). If you use `java.net.http.HttpClient` directly, prefer its synchronous
  API and reach for async only when explicitly needed.

## User-facing output
- User-facing strings (UI text, messages returned to end users) are plain text: no emoji.
- Do not build a sentence by concatenating fragments around a value (`"Deleted " + n + " file(s)"`).
  Write one whole message with positional arguments and format it. Concatenation encodes English
  word order and English pluralisation, so it cannot be translated at all — a translated build has
  to unpick every one. Singular and plural are two separate messages, never an appended `'s'`.
- `java.text.MessageFormat` treats a **single quote as its escape character**, so French text breaks
  twice over: `"L'assistant a traité {0} formulaires"` renders as `Lassistant a traité {0}
  formulaires` — apostrophe swallowed and argument unsubstituted. Double the apostrophes (`''`)
  before formatting, or use a wrapper that does (DARIAN's `TranslationMessageSource`).

## Testing
- Use AssertJ assertions rather than raw JUnit assertions.
- Do not prefix test methods with `test` or `should`. Name each test after the rule it
  verifies in the project's terms.
- Every test must be able to fail for a plausible bug no other test would catch. Delete
  tests that duplicate another test, and do not test what cannot fail, including records,
  enums, accessors, and pure delegation.
- Express inputs, boundaries, and edge-case variations of the same behavior as one
  parameterized test rather than separate methods.
- Assert the exact expected value or state with checks such as `isEqualTo` or
  `containsExactly`. Checks such as `isNotNull`, `isNotEmpty`, `startsWith`, or
  "no exception thrown" alone do not verify behavior.
- Prefer one behavior per test with as many assertions as that behavior needs, rather
  than separate tests each asserting one field.

## Comments and JavaDoc
- Default to no comments; let names carry the meaning.
- Comment only the non-obvious why: a hidden constraint, a subtle invariant, a workaround,
  or surprising behavior.
- Do not restate the signature or describe what the code obviously does.
- When you do write JavaDoc, prefer Markdown JavaDoc (`///`) over HTML-tagged `/** */`.

---

Adapted from Adam Bien's airails `java-conventions`, with Rob's changes for Spring Boot:
constructor injection (not field), SLF4J `log` (not `System.Logger`/`LOGGER`), `private` by
default (not package-private for tests), `final` for injected dependencies, Spring
stereotypes and `RestClient` where they fit, plus Rob's rules for Jackson, exception
handling, and user-facing text.