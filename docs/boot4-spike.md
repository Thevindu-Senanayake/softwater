# Spring Boot 4 compatibility spikes

## Pinned versions

| Component | Version | Pin date | Evidence |
| --- | --- | --- | --- |
| Gradle Wrapper | 9.3.1 | 2026-12-08 | `./gradlew --version` on Java 25.0.2. The distribution and generated wrapper JAR match Gradle's [published SHA-256 checksums](https://gradle.org/release-checksums/#v9.3.1). |

## T0-SPIKE-A

| Criterion | Result | Evidence | Required spec changes |
| --- | --- | --- | --- |
| S0-12 | BLOCKED | Spring Framework 7's `SpringExtension`, used by `@SpringBootTest` for the `@MockitoBean` probe, requires JUnit Jupiter 6 or higher. [Spring Framework 7 test documentation](https://docs.spring.io/spring/reference/7.0/testing/testcontext-framework/support-classes.html) | Use the Boot-managed JUnit Jupiter 6 release for the spike and update the JUnit 5 requirements in `specs/00-ARCHITECTURE.md` §2 and `specs/01-platform-and-identity.md` §4.1, subject to the maintainer's decision on SW-99. |

The wrapper startup and checksum verification cover the Gradle portion of S0-1. The skeleton build and the other spike criteria are pending.
