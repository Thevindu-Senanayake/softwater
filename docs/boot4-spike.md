# Spring Boot 4 compatibility spikes

## Pinned versions

Pins recorded on 2026-12-08. The Gradle version catalog pins the Spring Boot and Modulith BOMs and the dependencies outside them. Managed versions below were resolved through the Spring Boot BOM.

| Component | Version | Pin source |
| --- | --- | --- |
| Gradle Wrapper | 9.3.1 | `gradle-wrapper.properties`. The distribution and generated wrapper JAR match [the published checksums](https://gradle.org/release-checksums/#v9.3.1). |
| Java | 21 | Gradle toolchain. Verified with Temurin 21.0.13.1. The wrapper also starts on Java 25.0.2. |
| Spring Boot | 4.2.0 | Spring Boot plugin and BOM |
| Spring dependency management plugin | 1.1.7 | Version catalog |
| Spring Framework | 7.1.0 | Boot BOM |
| Spring Security | 7.2.0 | Boot BOM |
| Spring Batch | 6.1.0 | Boot BOM |
| Spring Modulith | 2.2.0 | Modulith BOM |
| Jackson | 3.1.8 | Boot BOM |
| Hibernate ORM | 7.4.15.Final | Boot BOM |
| Flyway | 12.11.0 | Boot BOM |
| Testcontainers | 2.0.5 | Boot BOM |
| JUnit Jupiter and Platform | 6.1.3 | Boot BOM (D-099) |
| AssertJ | 3.27.7 | Boot BOM |
| springdoc-openapi | 3.2.1 | Version catalog |
| Firebase Admin | 9.12.0 | Version catalog |
| REST Assured | 7.0.0 | Version catalog |
| WireMock standalone | 3.13.2 | Version catalog |
| jqwik | 1.10.2 | Version catalog |
| ArchUnit | 1.5.1 | Version catalog |
| JaCoCo | 0.8.14 | Version catalog |
| Foojay toolchain resolver | 1.0.0 | `settings.gradle.kts`. Downloads the JDK 21 toolchain when none is installed. |

## T0-SPIKE-A

Use fully qualified class names in the Tests column. `Boot4SpikeReportTest` runs the named classes with the JUnit Platform. Use `—` for a criterion with command-only evidence.

| Criterion | Result | Tests | Evidence | Required spec changes |
| --- | --- | --- | --- | --- |
| S0-1 | PASS | — | `./gradlew build` | None. See the version table. The spike archive is a plain JAR. PI-01 supplies the application entry point. |
| S0-2 | PASS | `com.softwater.spike.SchemaRulesSpikeTest` | `bash contracts/compile.sh` (169 files), `./gradlew :app:dependencies` (contains `project :contracts`), `./gradlew test --tests '*SchemaRulesSpikeTest'` (zero violations) | None |
| S0-6 | PASS | `com.softwater.spike.JacksonMoneySpikeTest` | `./gradlew test --tests '*JacksonMoneySpikeTest'` | Use `tools.jackson.databind.module.SimpleModule` with `ValueSerializer` and `ValueDeserializer` in spec 01 §4.7. A module bean is registered on Boot's `JsonMapper`. |
| S0-11 | PASS | `com.softwater.spike.SecuritySpikeIT` | `./gradlew test --tests '*SecuritySpikeIT'` | In spec 01 §4.4, use `AuthorizationManagerBeforeMethodInterceptor` with an annotation pointcut. Configure `NimbusJwtDecoder` using `JwtValidators.createDefaultWithIssuer` and `JwtAudienceValidator`. |
| S0-12 | PASS | `com.softwater.spike.OpenApiSpikeIT`, `com.softwater.spike.MockBeanReplacementSpikeTest` | `./gradlew test --tests '*OpenApiSpikeIT' --tests '*MockBeanReplacementSpikeTest'` | Use `org.springdoc:springdoc-openapi-starter-webmvc-ui` for spec 01 §4.12. Replace `@MockBean` and `@SpyBean` with Framework's `@MockitoBean` and `@MockitoSpyBean` from `org.springframework.test.context.bean.override.mockito`. The Spring test extension runs on Boot-managed Jupiter 6 (D-099). |
| S0-13 | PASS | `com.softwater.spike.RestAssuredSpikeIT`, `com.softwater.spike.WireMockSpikeIT`, `com.softwater.spike.JqwikSpikeTest`, `com.softwater.spike.ArchUnitSpikeTest` | `./gradlew test --tests '*RestAssuredSpikeIT' --tests '*WireMockSpikeIT' --tests '*JqwikSpikeTest' --tests '*ArchUnitSpikeTest'` | In spec 01 §4.1, use REST Assured's `ObjectMapperType.JACKSON_3` for explicit Jackson 3 mapping and `org.wiremock:wiremock-standalone` to keep WireMock's server dependencies isolated. |

### Verified build and test APIs

- Boot 4 uses `spring-boot-starter-webmvc`, `spring-boot-starter-security-oauth2-resource-server`, and `spring-boot-starter-webmvc-test`. The last provides `org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc`.
- `org.springframework.boot.test.web.server.LocalServerPort` supplies the random HTTP port used by the OpenAPI and REST Assured probes.
- The resource-server probe generates an RSA signing key in memory and publishes its public JWKS through WireMock. The separate checked-in fixture contains public key material for the WireMock proof.
- The schema test scans each module's migrations together for RLS coverage. It treats a UUID `org_id` primary key as non-null and verifies that duplicate migration versions fail.
- `integrationTest` can use `testFixtures` and ordinary test dependencies. PI-01 owns wiring it into `check`.

## T0-SPIKE-B

Spring Boot 4.2.0, Spring Modulith 2.2.0, and Testcontainers 2.0.5 use the pins recorded on 2026-12-08 above.

| Criterion | Result | Tests | Evidence | Required spec changes |
| --- | --- | --- | --- | --- |
| S0-4 | PASS | `com.softwater.architecture.ModularityTests`, `com.softwater.architecture.ModularityNegativeTest` | `./gradlew test --tests '*ModularityTests' --tests '*ModularityNegativeTest'`. All 14 platform API packages merge into `platform::api`, including contract types from the contracts JAR. The isolated `customers` fixture's reference to `billing.internal` makes `verify()` throw. | None. |
| S0-5 | PASS | `com.softwater.architecture.AllowedEdgesTest` | `./gradlew test --tests '*AllowedEdgesTest'`. The seven declared dependency sets resolved by Modulith match `allowed-edges.csv`. | None. |
| S0-8 | PASS | `com.softwater.spike.ModulithEventsSpikeIT` | `./gradlew integrationTest --tests '*ModulithEventsSpikeIT'`. PostgreSQL 16 confirmed the nine column names, types, and nullability of `platform.event_publication` against V2. The pinned JDBC JAR's `schemas/v2/schema-postgresql.sql` and `schemas/v2/schema-postgresql-archive.sql` both have zero column differences from V2 after accounting for PostgreSQL's `TIMESTAMP WITH TIME ZONE` and `INT` aliases. The async listener read committed publisher data and completed the registry entry. The synchronous listener shared the publisher transaction and its exception rolled back both writes. | In spec 01 §4.2, use `spring.modulith.events.jdbc.schema=platform` and set `spring.modulith.events.jdbc.schema-initialization.enabled=false` for Flyway-managed DDL. V2 needs zero column changes. |

## T0-SPIKE-D

Verified 2026-12-10 with the 2026-12-08 version catalog and BOM pins. The data-layer probes ran on Temurin 21.0.13.1, Boot 4.2.0, Spring Framework 7.1.0, Batch 6.1.0, Hibernate ORM 7.4.15.Final, Flyway 12.11.0, HikariCP 7.1.0, PostgreSQL JDBC 42.7.14 and Testcontainers 2.0.5. The `postgres:16` container reported PostgreSQL 16.16.

| Criterion | Result | Tests | Evidence | Required spec changes |
| --- | --- | --- | --- | --- |
| S0-3 | PASS | `com.softwater.spike.FlywaySpikeIT`, `com.softwater.spike.SchemaRulesSpikeTest` | `./gradlew integrationTest --tests '*SpikeIT'` and `./gradlew test --tests '*Boot4SpikeReportTest' -Dspike=D` | None. Seven schema-local histories validate. Applying platform V2 leaves identity's applied version at V1. |
| S0-7 | PASS | `com.softwater.spike.TenantRunAsSpikeIT` | `./gradlew integrationTest --tests '*SpikeIT'` | None. I-RLS-RUNAS-4 runtime half verified here; the ArchUnit allow-list half is ARCH rule 9, verified by PI-04. |
| S0-16 | PASS | `com.softwater.spike.HibernateConverterSpikeIT` | `./gradlew integrationTest --tests '*SpikeIT'` | None. Brief gap G-92 authorizes the test-only `JpaSpikeEntities.MoneySample` mapping of `identity.package.rental` (`numeric(20,2)`) for the `12.50` round-trip. The UUID sample uses `migration.run.id` from platform V4. Hibernate validates all six column families with `spring.jpa.hibernate.ddl-auto=validate`. |
| S0-17 | PASS | `com.softwater.spike.JdbcClientSpikeIT` | `./gradlew integrationTest --tests '*SpikeIT'` | None. `NamedParameterJdbcTemplate.batchUpdate` reported 1 for each of 1,000 journal inserts. `JdbcClient` locked account rows in ID order and read the latest visible journal line per account with `distinct on`. |
| S0-18 | PASS | `com.softwater.spike.JpaPropertiesSpikeIT` | `./gradlew integrationTest --tests '*SpikeIT'` | In spec 01 §3.3, use `spring.jpa.open-in-view=false`, `spring.jpa.properties.hibernate.jdbc.time_zone=UTC` and `spring.jpa.properties.hibernate.cache.use_second_level_cache=false` as the Boot configuration keys. |

## T0-SPIKE-C

| Criterion | Result | Tests | Evidence | Required spec changes |
| --- | --- | --- | --- | --- |
| S0-9 | FAIL (decision pending) | — | Compare `schema/platform/V3__platform_batch.sql` with `org/springframework/batch/core/schema-postgresql.sql` in the pinned `spring-batch-core-6.1.0.jar` (2026-12-08). The artifact's JDBC repository configuration uses the `JOB_INSTANCE_SEQ` suffix. | Have PI-02 align V3 with the Batch 6 PostgreSQL schema by replacing `platform.batch_job_seq` with `platform.batch_job_instance_seq`. Update the V3 entry and assumption A-PLT-02 in spec 01 §§3.1 and 10. |

After normalizing the table prefix, constraint names, explicit `DEFAULT NULL` clauses, and Softwater's `platform.grant_app` call, the DDL diff is one sequence name. The partition and RLS tests are pending the S0-9 decision.
