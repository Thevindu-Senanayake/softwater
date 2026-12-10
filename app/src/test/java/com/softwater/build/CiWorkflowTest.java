package com.softwater.build;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

class CiWorkflowTest {
    private Map<?, ?> jobs;

    @BeforeEach
    void loadWorkflow() throws IOException {
        var workflow = Path.of(System.getProperty("softwater.rootDir"), ".github/workflows/ci.yml");
        try (var input = Files.newInputStream(workflow)) {
            Map<?, ?> document = new Yaml(new SafeConstructor(new LoaderOptions())).load(input);
            jobs = (Map<?, ?>) document.get("jobs");
            assertThat(jobs).as("workflow jobs").isNotNull();
        }
    }

    @Test
    void runsTheStageOneBuildAndBriefLintCommands() {
        assertCommand("contracts-javac", "bash contracts/compile.sh");
        assertCommand("unit-and-architecture", "./gradlew test --no-daemon");
        assertCommand("integration", "./gradlew integrationTest --no-daemon");
        assertCommand("e2e", "./gradlew e2eTest jacocoTestReport jacocoTestCoverageVerification --no-daemon");
        assertCommand("brief-lint", "node tools/lint-briefs.js");

        var e2eDependencies = (List<?>) job("e2e").get("needs");
        assertThat(e2eDependencies).isEqualTo(List.of("unit-and-architecture", "integration"));
    }

    @Test
    void scansForSecretsAndFailsOnFixedHighOrCriticalVulnerabilities() {
        assertAction("gitleaks/gitleaks-action");
        var trivy = assertAction("aquasecurity/trivy-action");
        var options = (Map<?, ?>) trivy.get("with");
        assertThat(options.get("scan-type")).isEqualTo("fs");
        assertThat(options.get("scan-ref")).isEqualTo(".");
        assertThat(options.get("severity")).isEqualTo("HIGH,CRITICAL");
        assertThat(options.get("ignore-unfixed")).isEqualTo(true);
        assertThat(options.get("exit-code")).isEqualTo("1");
    }

    private Map<?, ?> job(String name) {
        var job = (Map<?, ?>) jobs.get(name);
        assertThat(job).as("job %s", name).isNotNull();
        return job;
    }

    private List<?> steps(String name) {
        var steps = (List<?>) job(name).get("steps");
        assertThat(steps).as("steps for %s", name).isNotEmpty();
        return steps;
    }

    private void assertCommand(String job, String command) {
        assertThat(steps(job).stream()
                .map(step -> ((Map<?, ?>) step).get("run"))
                .filter(String.class::isInstance)
                .map(String.class::cast)
                .flatMap(String::lines))
                .as("commands for %s", job)
                .contains(command);
    }

    private Map<?, ?> assertAction(String action) {
        var actionStep = steps("security").stream()
                .map(step -> (Map<?, ?>) step)
                .filter(step -> step.get("uses") instanceof String uses && uses.startsWith(action + "@"))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Missing security action " + action));
        assertThat((String) actionStep.get("uses")).matches(Pattern.quote(action) + "@v\\d+\\.\\d+\\.\\d+");
        return actionStep;
    }
}
