package com.softwater;

import com.softwater.testsupport.PostgresTestContainer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import tools.jackson.databind.json.JsonMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        useMainMethod = SpringBootTest.UseMainMethod.ALWAYS)
@ActiveProfiles("test")
@Import(ContextStartsIT.ApplicationEntityScan.class)
class ContextStartsIT {
    @LocalServerPort
    private int port;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry properties) {
        properties.add("spring.datasource.url", PostgresTestContainer::getJdbcUrl);
        properties.add("spring.datasource.username", () -> PostgresTestContainer.APP_USER);
        properties.add("spring.datasource.password", () -> PostgresTestContainer.APP_PASSWORD);
        properties.add("softwater.migration.url", PostgresTestContainer::getJdbcUrl);
        properties.add("softwater.migration.user", () -> PostgresTestContainer.OWNER_USER);
        properties.add("softwater.migration.password", () -> PostgresTestContainer.OWNER_PASSWORD);
    }

    @Test
    void startsAgainstPostgresAndReportsUp(@Autowired JdbcClient jdbc) throws Exception {
        assertThat(jdbc.sql("select current_user").query(String.class).single())
                .isEqualTo(PostgresTestContainer.APP_USER);

        var request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/actuator/health"))
                .timeout(Duration.ofSeconds(10)).build();
        try (var client = HttpClient.newHttpClient()) {
            var health = client.send(request, HttpResponse.BodyHandlers.ofString());
            assertThat(health.statusCode()).isEqualTo(200);
            assertThat(JsonMapper.builder().build().readTree(health.body()).path("status").asString()).isEqualTo("UP");
        }
    }

    // The Hibernate spike maps tables on its own test database.
    @TestConfiguration(proxyBeanMethods = false)
    @EntityScan(basePackages = {
            "com.softwater.identity", "com.softwater.customers", "com.softwater.inventory", "com.softwater.notifications"
    })
    static class ApplicationEntityScan {}
}
