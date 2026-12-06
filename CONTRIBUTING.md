# Contributing to krandom

> **kRandom is no longer developed and will be archived.** New contributions, bug fixes included, go to its
> successor, [random-data-generator](https://github.com/frikit/random-data-generator-core); see its contributing
> guide. The rest of this page describes how kRandom was built and checked, for reference.

Thank you for your interest in contributing to krandom! This document describes the workflow and requirements for contributing.

Before changing code, read the development guides: [architecture](docs/development/architecture.md),
[determinism and compatibility](docs/development/determinism-and-compatibility.md),
[adding a generator](docs/development/adding-a-generator.md) and
[testing and the gate](docs/development/testing.md). Automated contributors start with
[AGENTS.md](AGENTS.md).

## Prerequisites

- **Java 21** (Temurin recommended) to build
- The included Gradle wrapper

Verify your setup:

```bash
java -version   # must report 21+
./gradlew --version
```

The Java modules (`core`, `jackson`, `junit`, `spring-boot-starter`) run on Java 17 or later, so their
main and test code keeps to the Java 17 API and language: the JDK 21 build compiles them with
`--release 17`, which rejects anything newer, and CI runs their tests on Java 17. A core test that needs
Java 21, such as one on virtual threads, goes in `core/src/java21Test/java`, which compiles with
`--release 21`; its `java21Test` task runs in the pre-commit gate and in CI's Java 21 and Java 25 jobs,
and skips itself on an older test Java.

## Development workflow

1. **Fork** the repository and clone your fork.
2. **Create a branch** from `main` for your change.
3. **Make your changes** — keep commits focused and atomic.
4. **Run the pre-commit checks** before pushing:

   ```bash
   ./scripts/pre_commit_check.sh
   ```

   The full gate applies formatting and license headers, then verifies Markdown formatting,
   repository and docs-site links, documentation facts, pinned build inputs, compilation, module
   boundaries, public API compatibility, release SBOMs, Javadoc, all tests (forced to rerun),
   critical-path mutation testing, and exact core coverage.

   While iterating, `./scripts/pre_commit_check.sh --fast` keeps formatting, documentation checks,
   compilation, module boundaries, public API compatibility, tests, and the core coverage gate, but
   reuses up-to-date test results and skips mutation testing and SBOM validation. Run the full gate
   before pushing.

5. **Open a pull request** against `main`.

## Code quality gates

- **Coverage**: `krandom-core` enforces exact 100% line, branch, instruction, method, class, and
  complexity coverage via JaCoCo; its report is uploaded to Codecov. New core code must be covered
  by tests. The integration modules (`jackson`, `junit`, `spring-boot-starter`, `kotest-extensions`,
  and `kotlin-dsl`) generate JaCoCo reports in `<module>/build/reports/jacoco/test` and enforce
  per-module line and branch floors (`integrationCoverageFloors` in the root `build.gradle.kts`,
  set from the coverage measured when each floor was introduced or raised); the pre-commit summary
  prints their line and branch coverage. Raise a module's floor when you add tests; new integration
  code still needs behavior tests.
- **Mutation testing**: deterministic, safety-sensitive, object, and schema paths must retain at
  least an 85% mutation score and 98% mutated-class line coverage. Expand targets incrementally
  around meaningful branching, review survivors by behavior, and do not treat 100% as a goal when
  equivalent or implementation-only mutations remain.
- **Nullness**: every `krandom-core` package is `@NullMarked` (JSpecify), and `compileJava` runs
  NullAway in JSpecify mode through Error Prone, so a missing `@Nullable` or a possible `null`
  dereference fails compilation. NullAway also checks the tests in `core/src/nullnessTest/java`, which
  call the public API as null-marked consumer code does, so a test there fails to compile when the API
  stops accepting what such code passes it, such as a nullable type argument. The other test sources
  are not checked.
- **Public API compatibility**: a minor or patch release keeps the public API that
  [VERSIONING.md](VERSIONING.md) defines. `./gradlew checkApiCompatibility` compares the Java jars
  with the `apiBaselineVersion` release on Maven Central using japicmp, and the ABI dumps of the
  Kotlin modules with the baseline dumps under `<module>/api/`. Additions pass; a removed or
  incompatibly changed declaration fails, one line per declaration. `check` and the pre-commit gate
  run it. To retire API, deprecate it; see
  [Public API compatibility](docs/release-runbook.md#public-api-compatibility). While the development
  line is a major `N.0.0-SNAPSHOT`, a break that the major release's plan names is listed, exactly as
  the check prints it, in `<module>/api/accepted-breaks-N.0.txt` in the same pull request, and review
  approves each entry; see [Accepted breaks](docs/release-runbook.md#accepted-breaks).
- **Module boundaries**: `scripts/verify_module_boundaries.sh` requires a unique JPMS module name
  for every published jar and rejects packages split across published jars.
- **Release SBOMs**: `./gradlew verifyReleaseSboms` generates and validates the CycloneDX JSON and XML
  SBOM of every published module.
- **Documentation**: the pre-commit gate checks Markdown formatting, repository and docs-site
  links, and the version, module, and locale facts in `gradle.properties`. CI checks the same
  formatting, repository links, and facts; the documentation workflow checks docs-site links.
- **Dependency integrity**: dependencies resolve against reviewed SHA-256 checksums in
  `gradle/verification-metadata.xml`; see [dependency reproducibility](docs/development/dependency-reproducibility.md)
  for updating it, including for Dependabot pull requests.
- **Formatting**: Spotless formats Java with [Palantir Java Format](https://github.com/palantir/palantir-java-format)
  and Kotlin sources and Gradle scripts with [ktlint](https://pinterest.github.io/ktlint/), and applies
  the MIT license header; `.editorconfig` carries the shared indentation and 120-column line length.
  Run `./gradlew spotlessApply` before committing. `spotlessCheck` is part of `check`, so the
  pre-commit gate and CI reject unformatted code. The one-time reformat commit is listed in
  `.git-blame-ignore-revs`; run `git config blame.ignoreRevsFile .git-blame-ignore-revs` once so
  local `git blame` skips it (GitHub's blame view reads the file automatically).
- **Tests**: all tests must pass. Java modules use JUnit Jupiter; Kotlin modules use Kotest.

CI additionally runs the tests of the Java modules on Java 17, 21 and 25, reports the public API check
in a job of its own, requires the GraalVM native-image smoke test, and runs every consumer example
against the locally published snapshot.

## Maintenance tools

These scripts are run by hand; none of them is part of the pre-commit gate.

- `scripts/update_verification_metadata.sh` records checksums for every CI and pre-commit task
  graph after a dependency update.
- `scripts/fix_dependabot_pr.sh <pull-request-number>` runs that update for a Dependabot branch in
  a temporary worktree under the JDKs in `KRANDOM_METADATA_JDKS` and commits the result; see
  [dependency reproducibility](docs/development/dependency-reproducibility.md).
- `scripts/upgrade_latest_gradle.sh` moves the Gradle wrapper to the latest release with its pinned
  distribution checksum; Dependabot normally proposes wrapper updates.
- `scripts/verify_examples_local.sh` publishes the snapshot to Maven local and runs the consumer
  examples; `KRANDOM_REQUIRE_SCALA_TOOLS=true` makes missing sbt or Mill an error.
- `scripts/verify_native_image.sh` builds the native-image smoke fixture. It skips when
  `native-image` is missing unless `KRANDOM_REQUIRE_NATIVE_IMAGE=true`, which CI sets.
- `scripts/run_benchmarks.sh` runs JMH and regenerates the benchmark dashboard.
- `scripts/verify_release_rehearsal.sh` and `scripts/verify_examples_central.sh` are release steps
  described in the [release runbook](docs/release-runbook.md).

## What makes a good contribution

- **Bug fixes** with a reproducing test case.
- **New generators** that follow the existing `Generator<T>` pattern and include locale-aware data where applicable.
- **Locale data expansion** — see [locale contribution guide](docs/locale-contribution-guide.md) for adding or improving locale datasets.
- **Documentation improvements** — especially usage examples and API guides.
- **Performance improvements** backed by JMH benchmark data.
- **Domain data packs and extensions** — long-tail providers are welcome when they have a clear
  fixture use case, source, license, checksum, safety classification, maintainer, and invariant
  tests. Use a configuration-scoped `KRandomModule` for provider/schema contributions or a
  verified `LocalDataPack` for offline datasets; do not add global registration or runtime
  network loading.

## Pull request guidelines

- Keep PRs focused on a single concern.
- Include tests for new functionality.
- Update relevant documentation if the public API changes.
- Describe user-visible changes, including added and deprecated API, in the `Unreleased` section of
  [CHANGELOG.md](CHANGELOG.md).
- Ensure the full `./scripts/pre_commit_check.sh` (without `--fast`) passes locally before requesting review.
- Write a clear PR description explaining *what* and *why*.

## Reporting issues

Report bugs and request features in the
[random-data-generator issues](https://github.com/frikit/random-data-generator-core/issues). Include:

- Java version and OS
- Minimal reproducing code or test case
- Expected vs. actual behavior

## License

By contributing, you agree that your contributions will be licensed under the [MIT License](LICENSE).
