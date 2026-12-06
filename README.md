# kRandom

> **kRandom is no longer developed and will be archived.** Its successor is
> [random-data-generator](https://github.com/frikit/random-data-generator-core), which started from the kRandom 4.1.0
> code and covers Java, Kotlin and Scala; new work happens there. See its
> [documentation](https://frikit.github.io/random-data-generator-core/) and the
> [migration guide from kRandom](https://frikit.github.io/random-data-generator-core/from-krandom/). It has a new
> package (`io.github.frikit.rdg`), new Maven coordinates (`io.github.frikit:random-data-generator-*`) and a
> cleaned-up API, and many generators give different values for the same seed. kRandom 4.1.0 stays on Maven Central
> and keeps working.

[![tests + coverage](https://github.com/frikit/krandom/actions/workflows/continuous-integration-workflow.yml/badge.svg)](https://github.com/frikit/krandom/actions/workflows/continuous-integration-workflow.yml)
[![codecov](https://codecov.io/github/frikit/krandom/graph/badge.svg?token=CpcHkmbzo7)](https://codecov.io/github/frikit/krandom)
[![Maven Central](https://img.shields.io/maven-central/v/io.github.frikit/krandom-core?label=maven%20central)](https://central.sonatype.com/artifact/io.github.frikit/krandom-core)
[![License: MIT](https://img.shields.io/badge/license-MIT-green.svg)](LICENSE)

kRandom is a random and fake-data generation toolkit for Java 17 and later, from 3.1.0 (3.0.x needs Java 21). The repository is centered on the Java core plus focused integration modules for Jackson, Spring Boot, property-based testing, and Kotlin DSL usage.

## Modules

| Module | Purpose |
|:---|:---|
| `bom` | Maven/Gradle bill of materials for aligning published module versions |
| `core` | Main implementation: generators, object generation, schema DSL, provider hub |
| `jackson` | Jackson 3 (`tools.jackson`) integration on top of `core`; not a Jackson 2 (`com.fasterxml.jackson.databind`) module |
| `junit` | JUnit Jupiter extension: per-test seeds, `@KrandomSeed` pinning, failure-seed reporting with Gradle/Maven replay commands |
| `spring-boot-starter` | Spring Boot 4.x auto-configuration for `core` (requires Spring Boot 4.x on the consumer) |
| `kotest-extensions` | Kotest `Arb` adapters for property-based tests |
| `kotlin-dsl` | Kotlin DSL for object generation rules |
| `benchmarks` | JMH and macro-profile workloads, including competitor comparisons |
| `examples/` | Consumer examples for Java, Kotlin, and Scala build-tool combinations using `core` directly |
| `docs-site/` | Public documentation site source |
| `docs/` | Maintained migration, release, benchmark, contribution, and development documentation |

## Current status

- Latest stable release: `4.1.0`, the last kRandom release; current repository development line: `4.2.0-SNAPSHOT`,
  which will not be released.
- Java-first architecture.
- `core` is the only behavior source of truth.
- `bom` aligns the versions of all published modules.
- `jackson`, `junit`, `spring-boot-starter`, `kotest-extensions`, and `kotlin-dsl` are published integration modules.
- `benchmarks` stays in-repo for performance profiling but is not a published consumer module.
- From 3.1.0 every published module runs on Java 17 or later (3.0.x needs Java 21). Building the repository
  needs JDK 21 or later.
- CI runs the tests of the Java modules on Java 17, Java 21, and Java 25, with separate GraalVM
  native-image and critical-path mutation jobs.
- Local quality checks are standardized through `./scripts/pre_commit_check.sh`.
- Published to Maven Central under `io.github.frikit`. See [`docs/release-runbook.md`](docs/release-runbook.md) for the release process.

## What the core currently covers

- Primitive and numeric generators
- Text, lorem-style content, and provider-token templates
- Date/time, timezone, and legacy `Calendar` values
- Network and internet generators
- Locale-aware user/address data plus random supported `Locale` values
- Finance and identifier formats
- Geohash and coordinate-adjacent location data
- File/system/version values
- Selection combinators such as `pick`, `shuffle`, `weighted`, `repeat`, and `unique`
- Reflection-based object graph generation
- Schema-like record generation with `Field` and `Schema`
- Extensible provider lookup with `ProviderHub`

## Quick usage

```java
import io.github.frikit.krandom.generator.Generators;

int roll = Generators.ofInt(1, 7).generate();
String name = Generators.ofFullName().generate();
String email = Generators.ofEmail().generate();
String label = Generators.ofProviderTemplate("{firstname}-##").generate();
```

Kotlin consumers can use the same core API directly, or the fixture DSL from
`krandom-kotlin-dsl`:

```kotlin
import io.github.frikit.krandom.dsl.krandom

val user = krandom<User> {
    config { seed(42L) }
    rule("firstName") { "Ada" }
    exclude("password")
}
```

## Choosing an API

- Use `Krandom.seeded("checkout-fixtures", Locale.UK)` for seeded fixture values in tests: one object that returns plain values (`fake.firstName()`, `fake.birthday(25, 80)`, `fake.postalCode()`), with an independent stream per method.
- Use scalar generators like `Generators.ofInt(...)`, `Generators.ofEmail()`, or `Generators.ofCity()` when you need a few direct values.
- Use the domain namespaces — `Generators.person()`, `Generators.finance()`, `Generators.location()`, `Generators.network()`, `Generators.text()`, `Generators.commerce()`, `Generators.identifier()`, `Generators.datetime()` — when you want a discoverable, IDE-friendly entry point per domain (each also accepts a `GeneratorConfig`).
- Use `ObjectGenerator<T>` when you want an existing DTO / record populated with realistic defaults.
- Use `ObjectFaker<T>` when you need explicit fixture rules or typed nested overrides, and
  `ObjectFaker.strict()` to report root properties without a rule and unused, ambiguous or shadowed
  rules before generating. Use immutable `ObjectModel<T>` values for reusable, composable fixture
  definitions.
- Set `GeneratorConfig.Builder.generationReportListener(...)` to see how object generation produced each
  value, its seed source, recipe settings, provider, matched rule, constraints, safety policy and fallback
  decisions, without the value itself.
- Use `Field` + `Schema` when you want row-style payloads or formatted export output such as JSONL,
  JSON, CSV, XML, SQL, YAML, or TOML.

The public docs now also include a dedicated guide: [Choosing an API](docs-site/guides/choosing-an-api.md).

## Performance

krandom's scalar generators are significantly faster than comparable JVM libraries. Checked-in
full benchmark reports are stored in [`docs/benchmarks/`](docs/benchmarks/); the
[methodology](docs/benchmarks/METHODOLOGY.md) separates structural and semantic workloads and
defines the publication protocol and regression budgets.

**Scalar generation throughput** (single value per call, ops/s — higher is better):

| Benchmark | krandom | DataFaker | JavaFaker | krandom vs DataFaker |
|:---|---:|---:|---:|:---|
| firstName | **103,289,329** | 6,249,732 | 592,885 | 16.5x faster |
| email | **18,622,629** | 866,639 | 338,617 | 21.5x faster |
| streetAddress | **22,917,208** | 1,834,284 | 114,079 | 12.5x faster |

> JDK 21.0.12.1, JMH 1.37, arm64. See the [latest full report](docs/benchmarks/DASHBOARD.md) for object-population and bulk-generation numbers, methodology notes, and raw JMH output.

krandom's `ObjectGenerator` trades throughput for semantic realism — every field is populated with a domain-appropriate value (real names, valid emails, real cities) rather than arbitrary random bytes.

## Randomness model

Unseeded generators use the JDK's fast `Random` by default, which is appropriate for fixture and fake-data generation. Use `GeneratorConfig.builder().seed(...)` when output must be reproducible, `GeneratorConfig.builder().random(myRandom)` when a client owns the PRNG instance, `randomFactory(...)` for a fresh custom source per generator, or `secureRandom()` when a consumer explicitly needs a `SecureRandom` source. These source choices are mutually exclusive; `build()` rejects mixed configurations instead of applying call-order precedence.

`Generator.filter(predicate)` is bounded by default and throws if no generated value matches after 10,000 attempts. Use `filter(predicate, maxAttempts)` when a domain-specific predicate is intentionally rare.

## Concurrency and determinism

A `Generator` instance is **not thread-safe**: it holds a single mutable PRNG. Sharing one instance across threads is memory-safe (the backing `Random` is synchronized) but interleaves the random sequence — which destroys reproducibility — and serializes callers on the PRNG. The rule for multi-threaded services is **one generator instance per thread**:

```java
// Each thread builds its own generator from a shared, immutable config.
GeneratorConfig config = GeneratorConfig.builder().locale(Locale.US).build();
Generator<String> emails = Generators.threadLocal(() -> Generators.ofEmail(config));
```

`Generators.threadLocal(Supplier)` gives each thread its own instance from the supplied factory. What *is* safe to share:

- **`GeneratorConfig`** has immutable value fields and is safe to share when its caller-owned `Random`, factory, registry, and other extension objects are also used according to their own concurrency contracts. A configured caller-owned `Random` remains shared mutable state.
- **`ProviderHub`** registration is thread-safe; complete all registration before sharing the hub for lookups.
- **`ObjectGenerator` / `ObjectFaker` / `Schema`** are stateful per generation call and must be confined to one thread (one instance per thread).

**Determinism.** A fixed seed reproduces output only under **single-threaded** use of a given instance — concurrent calls race on PRNG call order. For reproducible per-thread data, derive a distinct seed per thread (e.g. `baseSeed ^ threadId`) and build one seeded config per thread. Object generation does not depend on the JVM's unspecified reflection order: fields are populated in a name-sorted order. Seeded output is not guaranteed to be identical across JDK builds, however: values drawn from JDK-supplied data — time-zone IDs from the JDK's tzdata (`ZoneIdGenerator`, `TimezoneGenerator`, zoned date-times), ISO country lists, and locale display names and date formats — follow the running JDK, so pin the JDK version when fixtures must match byte-for-byte across machines.

## Object semantic aliases

`ObjectGenerator` resolves common field names such as `firstName`, `email`, and `createdAt` through semantic providers. Projects with their own vocabulary can extend that lookup with a `SemanticFieldRegistry`:

```java
GeneratorConfig config = GeneratorConfig.builder()
    .objectSemanticRegistry(SemanticFieldRegistry.defaults().toBuilder()
        .alias("email", "contactMail")
        .build())
    .build();
```

## Build and verify locally

Ensure `java -version` reports Java 21+ before running the local checks.

```bash
./gradlew clean build
./scripts/pre_commit_check.sh
./scripts/verify_examples_local.sh
```

`pre_commit_check.sh` runs formatting, Markdown, link, and documentation-fact checks, compilation, module boundaries, release SBOM validation, Javadoc, tests, critical-path mutation testing, and the exact core coverage gate, and fails fast when Java 21+ is not active. `--fast` reuses up-to-date test results and skips mutation testing and SBOM validation while iterating.

`verify_examples_local.sh` publishes all current `krandom-*` consumer artifacts to Maven local and runs the consumer examples against that local snapshot. CI installs `sbt` and `mill` and runs the full matrix; locally the Scala examples are skipped unless those tools are installed or `KRANDOM_REQUIRE_SCALA_TOOLS=true` is set. The Java + Gradle example, and the Android example with Gradle, also run on Java 17 when Gradle detects a JDK 17 (`./gradlew javaToolchains`); CI sets `KRANDOM_REQUIRE_JAVA17=true`, which fails the run without one.

## Install

Module coordinates (group `io.github.frikit`):

| Artifact | Java module name |
|:---|:---|
| `io.github.frikit:krandom-bom` | — (Maven/Gradle platform) |
| `io.github.frikit:krandom-core` | `io.github.frikit.krandom` (explicit descriptor) |
| `io.github.frikit:krandom-jackson` | `io.github.frikit.krandom.jackson` |
| `io.github.frikit:krandom-junit` | `io.github.frikit.krandom.junit` |
| `io.github.frikit:krandom-spring-boot-starter` | `io.github.frikit.krandom.spring.boot.starter` |
| `io.github.frikit:krandom-kotest-extensions` | `io.github.frikit.krandom.kotest` |
| `io.github.frikit:krandom-kotlin-dsl` | `io.github.frikit.krandom.kotlin.dsl` |

The latest released version is `4.1.0`. Release availability is shown on
[GitHub Releases](https://github.com/frikit/krandom/releases) and
[Maven Central](https://central.sonatype.com/artifact/io.github.frikit/krandom-core).

### Gradle (Kotlin DSL)

```kotlin
dependencies {
    implementation("io.github.frikit:krandom-core:4.1.0")
}
```

### Gradle (Groovy DSL)

```groovy
dependencies {
    implementation 'io.github.frikit:krandom-core:4.1.0'
}
```

### Gradle with the BOM

```kotlin
dependencies {
    implementation(platform("io.github.frikit:krandom-bom:4.1.0"))
    implementation("io.github.frikit:krandom-core")
    testImplementation("io.github.frikit:krandom-junit")
}
```

### Maven

```xml
<dependency>
  <groupId>io.github.frikit</groupId>
  <artifactId>krandom-core</artifactId>
  <version>4.1.0</version>
</dependency>
```

In 2.0.0, multi-module consumers can import `krandom-bom` once and omit versions from individual
kRandom dependencies. The consumer examples exercise both direct core consumption and BOM-aligned
integration modules.

For local consumer verification against an unpublished snapshot, use
`./scripts/verify_examples_local.sh` or
`./gradlew publishToMavenLocal -PreleaseVersion=<version>`.

## Examples

Consumer examples live in [`examples/`](examples/). They are test-based examples rather than runnable demo apps, and they verify Maven-local consumption of core plus the published integration artifacts.

- Java + Gradle
- Java + Gradle integration modules
- Java + Maven
- Kotlin + Gradle
- Kotlin + Maven
- Kotlin + Android (local unit tests)
- Scala + sbt
- Scala + Mill

## Versioning

From 3.0.0, kRandom follows Semantic Versioning: only a major release removes or breaks public API,
and minor and patch releases keep seeded output the same unless a fix restores a documented contract.
[VERSIONING.md](VERSIONING.md) defines the public API, the deprecation rule, the determinism contract,
and the platform requirements; check the [changelog](CHANGELOG.md) before upgrading. To upgrade from
3.x to 4.0.0, follow the [migration guide](docs/migration/3.x-to-4.0.md).

## Getting help

- [random-data-generator issues](https://github.com/frikit/random-data-generator-core/issues) for bug reports and
  feature requests; kRandom itself gets no more changes
- [FAQ](docs-site/faq.md) for common questions, also published at [frikit.github.io/krandom](https://frikit.github.io/krandom/)

## Docs

- Public docs source: [`docs-site/`](docs-site/)
- Docs URL: [https://frikit.github.io/krandom/](https://frikit.github.io/krandom/)
- API reference (Javadoc): [javadoc.io/doc/io.github.frikit/krandom-core](https://javadoc.io/doc/io.github.frikit/krandom-core)
- Maintained project docs: [`docs/`](docs/)
- 3.x to 4.0 migration guide: [`docs/migration/3.x-to-4.0.md`](docs/migration/3.x-to-4.0.md)
- k-random migration guide: [`docs/migration/k-random-to-krandom.md`](docs/migration/k-random-to-krandom.md)

GitHub Pages deployment is wired through [`.github/workflows/github-pages.yml`](.github/workflows/github-pages.yml).

## Releases

Releases are published to Maven Central via the Central Portal
(<https://central.sonatype.com>). The release workflow lives at
[`.github/workflows/release-maven-central.yml`](.github/workflows/release-maven-central.yml)
and is documented in [`docs/release-runbook.md`](docs/release-runbook.md).
See the latest version on [Maven Central](https://central.sonatype.com/artifact/io.github.frikit/krandom-core)
or the [GitHub Releases](https://github.com/frikit/krandom/releases) page.
