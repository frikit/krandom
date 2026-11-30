/*
 * Copyright (c) 2026 krandom contributors
 *
 * Licensed under the MIT License. See LICENSE in the project root for license information.
 */
package io.github.frikit.krandom.dsl

import io.github.frikit.krandom.generator.`object`.exception.ObjectGenerationException
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.DescribeSpec
import io.kotest.matchers.shouldBe
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import java.util.Optional

class ConfigScopeSettingsTest :
    DescribeSpec({
        val fixedClock = Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC)

        describe("krandomConfig") {
            it("carries objectNullProbability into the built configuration") {
                krandomConfig { objectNullProbability(0.25) }.objectNullProbability shouldBe 0.25
            }

            it("carries objectOptionalEmptyProbability into the built configuration") {
                krandomConfig { objectOptionalEmptyProbability(0.75) }.objectOptionalEmptyProbability shouldBe 0.75
            }

            it("carries clock into the built configuration") {
                krandomConfig { clock(fixedClock) }.clock shouldBe fixedClock
            }
        }

        describe("krandom config block") {
            it("objectNullProbability(1.0) makes nullable fields null") {
                val fixture =
                    krandom<NullableSettingsFixture> {
                        config { objectNullProbability(1.0) }
                    }
                fixture.note shouldBe null
            }

            it("objectNullProbability(0.0) keeps nullable fields populated") {
                val fixture =
                    krandom<NullableSettingsFixture> {
                        config { objectNullProbability(0.0) }
                    }
                (fixture.note != null) shouldBe true
            }

            it("objectOptionalEmptyProbability(1.0) makes Optional fields empty") {
                val fixture =
                    krandom<OptionalSettingsFixture> {
                        config { objectOptionalEmptyProbability(1.0) }
                    }
                fixture.nickname.isPresent shouldBe false
            }

            it("objectOptionalEmptyProbability(0.0) keeps Optional fields present") {
                val fixture =
                    krandom<OptionalSettingsFixture> {
                        config { objectOptionalEmptyProbability(0.0) }
                    }
                fixture.nickname.isPresent shouldBe true
            }

            it("objectNullProbability(1.0) fails to construct a type with a non-null constructor parameter") {
                shouldThrow<ObjectGenerationException> {
                    krandom<NonNullSettingsFixture> { config { objectNullProbability(1.0) } }
                }
            }

            it("clock bounds the createdAt semantic field relative to the fixed clock") {
                val oldClock = Clock.fixed(Instant.parse("2000-01-01T00:00:00Z"), ZoneOffset.UTC)
                val fixture =
                    krandom<InstantSettingsFixture> {
                        config {
                            seed(42L)
                            clock(oldClock)
                        }
                    }
                val earliest = Instant.parse("1989-12-31T00:00:00Z")
                (fixture.createdAt >= earliest) shouldBe true
                (fixture.createdAt <= Instant.parse("2000-01-02T00:00:00Z")) shouldBe true
            }
        }

        describe("out-of-range probabilities") {
            it("rejects objectNullProbability above 1 and below 0") {
                shouldThrow<IllegalArgumentException> { krandomConfig { objectNullProbability(1.1) } }
                shouldThrow<IllegalArgumentException> { krandomConfig { objectNullProbability(-0.1) } }
                shouldThrow<IllegalArgumentException> { krandomConfig { objectNullProbability(Double.NaN) } }
            }

            it("rejects objectOptionalEmptyProbability above 1 and below 0") {
                shouldThrow<IllegalArgumentException> { krandomConfig { objectOptionalEmptyProbability(1.1) } }
                shouldThrow<IllegalArgumentException> { krandomConfig { objectOptionalEmptyProbability(-0.1) } }
                shouldThrow<IllegalArgumentException> { krandomConfig { objectOptionalEmptyProbability(Double.NaN) } }
            }

            it("rejects an out-of-range probability inside krandom config") {
                shouldThrow<IllegalArgumentException> {
                    krandom<NullableSettingsFixture> { config { objectNullProbability(2.0) } }
                }
            }
        }
    })

class NullableSettingsFixture {
    var id: Int = 0
    var note: String? = "initial"
}

class OptionalSettingsFixture {
    var id: Int = 0
    var nickname: Optional<String> = Optional.of("initial")
}

class InstantSettingsFixture {
    var createdAt: Instant = Instant.EPOCH
}

data class NonNullSettingsFixture(
    val name: String,
)
