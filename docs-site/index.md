---
layout: page
title: Home
permalink: /
---

> **kRandom is no longer developed and will be archived.** Its successor is
> [random-data-generator](https://github.com/frikit/random-data-generator-core); see its
> [documentation](https://frikit.github.io/random-data-generator-core/) and the
> [migration guide from kRandom](https://frikit.github.io/random-data-generator-core/from-krandom/). kRandom 4.1.0
> stays on Maven Central and keeps working.

# kRandom Java Documentation

kRandom is a Java random-data generation library built for test fixtures, seedable fake data, and
object graph population. The latest stable release is 4.1.0, which is used by the public
installation examples. Repository-local snapshots are intended for development verification.

This site is focused on the Java side only.

## What you can do

- Generate primitive, text, date/time, network, finance, file, commerce, and user/profile data.
- Build seeded deterministic generators for repeatable tests.
- Populate POJOs with `ObjectGenerator`.
- Build record batches with schema-style APIs (`Field` + `Schema`).
- Use `ProviderHub` for generic provider lookup/aliases/runtime extension.

## Quick links

- [Getting Started]({{ '/getting-started/' | relative_url }})
- [Generator Catalog]({{ '/generator-catalog/' | relative_url }})
- [Examples]({{ '/examples/' | relative_url }})
- [Guides]({{ '/guides/' | relative_url }})
- [FAQ]({{ '/faq/' | relative_url }})
- [API Reference (Javadoc)](https://javadoc.io/doc/io.github.frikit/krandom-core)

## Design direction (current)

- Java is the source-of-truth implementation.
- Consumer integrations build directly on `core`.
- Release integrations include Jackson, Spring Boot, Kotest, and the Kotlin DSL.
- Java remains the primary API, with Kotlin and property-testing modules focused on consumer ergonomics.
