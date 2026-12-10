plugins {
    java
    `java-test-fixtures`
    jacoco
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.dependency.management)
    alias(libs.plugins.pitest)
    alias(libs.plugins.test.retry)
}

repositories {
    mavenCentral()
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(libs.versions.java.get().toInt()))
    }
}

jacoco {
    toolVersion = libs.versions.jacoco.get()
}

dependencyManagement {
    imports {
        mavenBom(libs.modulith.bom.get().toString())
    }
}

dependencies {
    implementation(project(":contracts"))
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-security-oauth2-resource-server")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-jdbc")
    implementation("org.springframework.boot:spring-boot-starter-batch-jdbc")
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("org.springframework.boot:spring-boot-starter-cache")
    implementation("com.github.ben-manes.caffeine:caffeine")
    implementation("org.flywaydb:flyway-core")
    runtimeOnly("org.flywaydb:flyway-database-postgresql")
    runtimeOnly("org.postgresql:postgresql")
    implementation("org.springframework.modulith:spring-modulith-starter-core")
    implementation("org.springframework.modulith:spring-modulith-starter-jdbc")
    implementation("io.micrometer:micrometer-registry-prometheus")
    implementation("io.micrometer:micrometer-tracing-bridge-otel")
    runtimeOnly("io.opentelemetry:opentelemetry-exporter-otlp")
    implementation(libs.springdoc.webmvc)
    implementation(libs.firebase.admin)

    testFixturesImplementation(project(":contracts"))
    testFixturesImplementation("org.testcontainers:testcontainers-postgresql")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testImplementation("org.springframework.boot:spring-boot-starter-batch-test")
    testImplementation("org.springframework.security:spring-security-test")
    testImplementation("org.springframework.modulith:spring-modulith-starter-test")
    testImplementation("org.testcontainers:testcontainers-postgresql")
    testImplementation("org.junit.platform:junit-platform-launcher")
    testImplementation(libs.rest.assured)
    testImplementation(libs.wiremock)
    testImplementation(libs.jqwik)
    testImplementation(libs.archunit)
}

val integrationTest by sourceSets.creating {
    compileClasspath += sourceSets.main.get().output + sourceSets.testFixtures.get().output
    runtimeClasspath += sourceSets.main.get().output + sourceSets.testFixtures.get().output
}

configurations[integrationTest.implementationConfigurationName].extendsFrom(configurations.testImplementation.get())
configurations[integrationTest.runtimeOnlyConfigurationName].extendsFrom(configurations.testRuntimeOnly.get())

tasks.register<Test>("integrationTest") {
    testClassesDirs = integrationTest.output.classesDirs
    classpath = integrationTest.runtimeClasspath
    shouldRunAfter(tasks.test)
}

val e2eTest by sourceSets.creating {
    compileClasspath += sourceSets.main.get().output + sourceSets.testFixtures.get().output
    runtimeClasspath += sourceSets.main.get().output + sourceSets.testFixtures.get().output
}

configurations[e2eTest.implementationConfigurationName].extendsFrom(configurations.testImplementation.get())
configurations[e2eTest.runtimeOnlyConfigurationName].extendsFrom(configurations.testRuntimeOnly.get())

tasks.register<Test>("e2eTest") {
    testClassesDirs = e2eTest.output.classesDirs
    classpath = e2eTest.runtimeClasspath
    shouldRunAfter("integrationTest")
}

tasks.check {
    dependsOn("integrationTest", "e2eTest")
}

val schemaDirectory = rootProject.layout.projectDirectory.dir("schema")
val migrationModules = providers.fileContents(schemaDirectory.file("modules.txt")).asText.map { contents ->
    contents.lineSequence().map(String::trim).filter { it.isNotEmpty() && !it.startsWith("#") }.toList()
}

val copyMigrations by tasks.registering(Sync::class) {
    into(layout.buildDirectory.dir("generated-resources/migrations"))
    for (module in migrationModules.get()) {
        from(schemaDirectory.dir(module)) {
            into("db/migration/$module")
        }
    }
}

sourceSets.main {
    resources.srcDir(copyMigrations)
}

tasks.processResources {
    dependsOn(copyMigrations)
}

val selectedSpike = providers.systemProperty("spike").orElse("A")
tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    systemProperty("softwater.rootDir", rootDir.absolutePath)
    // Keep HTTP trace export assertions deterministic when application.yml is on the test classpath.
    if (name == "integrationTest" || (name == "test" && selectedSpike.get() == "E")) {
        systemProperty("management.tracing.sampling.probability", "1.0")
    }
}

val fixtureClasses = sourceSets.testFixtures.map { it.output }
val fixtureJar = tasks.testFixturesJar.flatMap { it.archiveFile }
sourceSets.testFixtures {
    // Modulith excludes Gradle's test class directories from its application scan.
    java.destinationDirectory.set(layout.buildDirectory.dir("classes/java/fixtureTest"))
}

tasks.test {
    inputs.dir(rootProject.layout.projectDirectory.dir("schema"))
    inputs.file(rootProject.layout.projectDirectory.file(".github/workflows/ci.yml"))
    inputs.file(rootProject.layout.projectDirectory.file("docs/boot4-spike.md"))
    inputs.file(rootProject.layout.projectDirectory.file("specs/00-DECISIONS.md"))
    systemProperty("spike", selectedSpike.get())
    if (selectedSpike.get() in setOf("B", "C", "D", "E")) {
        // Later reports name integration tests; make their classes visible to the report gate.
        classpath += integrationTest.runtimeClasspath
    }
    classpath = classpath.minus(files(fixtureJar)).plus(files(fixtureClasses))
}

val coverageSuites = listOf("test", "integrationTest", "e2eTest")
val coverageData = files(coverageSuites.map { suite -> layout.buildDirectory.file("jacoco/$suite.exec") })
tasks.jacocoTestReport {
    executionData.setFrom(coverageData)
    mustRunAfter(coverageSuites)
}

tasks.jacocoTestCoverageVerification {
    dependsOn(coverageSuites)
    executionData.setFrom(coverageData)
    violationRules {
        rule {
            limit {
                counter = "LINE"
                minimum = "0.75".toBigDecimal()
            }
        }
        rule {
            element = "PACKAGE"
            includes = listOf("com.softwater.platform.*", "com.softwater.identity.*")
            limit {
                counter = "LINE"
                minimum = "0.85".toBigDecimal()
            }
        }
    }
}

apply(from = "testing-layers.gradle.kts")
