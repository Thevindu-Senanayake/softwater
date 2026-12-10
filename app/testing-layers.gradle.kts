import java.nio.file.Files

val catalog = extensions.getByType<VersionCatalogsExtension>().named("libs")
val javaSourceSets = extensions.getByType<SourceSetContainer>()

// Keep the mutation sample off the application and architecture-test classpaths.
val mutationSample = "com/softwater/spike/MutationSpikeSample*.java"
javaSourceSets.apply {
    named("main") { java.exclude(mutationSample) }
    named("test") { java.exclude(mutationSample) }
    // Spring Modulith's ArchUnit importer excludes Gradle *Test class directories.
    named("testFixtures") {
        java.destinationDirectory.set(layout.buildDirectory.dir("classes/java/fixtureTest"))
    }
    create("mutationSpike") {
        java.setSrcDirs(listOf("src/main/java", "src/test/java"))
        java.include(mutationSample)
    }
}

dependencies {
    val proxy = catalog.findLibrary("datasource-proxy").get()
    add("testFixturesImplementation", proxy)
    add("integrationTestImplementation", proxy)
    add("integrationTestImplementation", "org.springframework.boot:spring-boot-starter-actuator")
    add("integrationTestImplementation", "org.springframework.boot:spring-boot-starter-opentelemetry")
    add("integrationTestImplementation", "org.springframework.boot:spring-boot-starter-webmvc")
    add("integrationTestImplementation", "org.springframework.boot:spring-boot-starter-jdbc")
    add("integrationTestImplementation", "io.micrometer:micrometer-registry-prometheus")
    add("integrationTestRuntimeOnly", "org.postgresql:postgresql")
    add("mutationSpikeImplementation", "org.junit.jupiter:junit-jupiter")
    add("mutationSpikeImplementation", "org.assertj:assertj-core")
    add("mutationSpikeRuntimeOnly", "org.junit.platform:junit-platform-launcher")
}

val postgresVersion = catalog.findVersion("postgres-spike").get().requiredVersion
tasks.withType<Test>().configureEach {
    systemProperty("softwater.spike.postgresVersion", postgresVersion)
}

val fixtureClasses = javaSourceSets.named("testFixtures").map { it.output }
val fixtureJar = tasks.named<Jar>("testFixturesJar").flatMap { it.archiveFile }
tasks.named<Test>("test") {
    classpath = classpath.minus(files(fixtureJar)).plus(files(fixtureClasses))
    val retryMarker = temporaryDir.resolve("spike-e-retry-attempt")
    systemProperty("softwater.spike.retryMarker", retryMarker.absolutePath)
    doFirst { Files.deleteIfExists(retryMarker.toPath()) }
    reports.junitXml.mergeReruns.set(true)
}
