# Softwater v2

Use JDK 21 and Docker with Compose. Run commands from the repository root. On Windows, use `gradlew.bat` in place of `./gradlew`.

## Build and test

```sh
./gradlew build
```

The build runs the unit, integration, and end-to-end suites. Integration tests start their own PostgreSQL containers. To run the coverage report and gates, use `./gradlew e2eTest jacocoTestReport jacocoTestCoverageVerification`.

## Run locally

```sh
docker compose up -d --wait postgres
./gradlew bootRun --args='--spring.profiles.active=local'
```

Compose starts PostgreSQL 16 on localhost with the `softwater` database and the development roles created by `docker/postgres/init/01-roles.sql`. The local profile uses those roles by default. Check the application with `curl --fail http://localhost:8080/actuator/health`. A healthy application returns `{"status":"UP"}`.

Use the variables listed in `.env.example` to override local defaults or configure other environments. Export application variables in the shell that launches Gradle or the executable JAR. Compose reads its variables separately.

Run `docker compose --profile observability up -d` to also start Grafana at `http://localhost:3000` and expose the OTLP ports on localhost. Run `docker compose --profile observability down` to stop the services and keep the database volume.
