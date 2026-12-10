package com.softwater.testsupport;

import org.testcontainers.lifecycle.Startables;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.MountableFile;

import java.nio.file.Path;

/** Shared PostgreSQL for integration and end-to-end tests. */
public final class PostgresTestContainer {
    public static final String APP_USER = "softwater_app";
    public static final String APP_PASSWORD = "softwater_app_dev";
    public static final String OWNER_USER = "softwater_owner";
    public static final String OWNER_PASSWORD = "softwater_owner_dev";

    private PostgresTestContainer() {}

    public static String getJdbcUrl() {
        return Instance.CONTAINER.getJdbcUrl();
    }

    private static class Instance {
        private static final PostgreSQLContainer CONTAINER = start();

        private static PostgreSQLContainer start() {
            var roles = Path.of(System.getProperty("softwater.rootDir", "."))
                    .resolve("docker/postgres/init/01-roles.sql");
            var container = new PostgreSQLContainer("postgres:16")
                    .withDatabaseName("softwater")
                    .withUsername("postgres")
                    .withCommand("postgres", "-c", "fsync=off", "-c", "max_connections=300", "-c", "wal_level=logical")
                    .withCopyFileToContainer(MountableFile.forHostPath(roles), "/docker-entrypoint-initdb.d/01-roles.sql")
                    .withReuse(!"true".equalsIgnoreCase(System.getenv("CI")));
            Startables.deepStart(container).join();
            return container;
        }
    }
}
