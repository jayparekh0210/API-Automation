package com.automation.hooks;

import com.automation.datareader.ConfigFileReader;
import com.automation.helper.Constant;
import com.automation.helper.TestContext;
import com.automation.objectmanager.FileReaderManager;
import io.cucumber.java.After;
import io.cucumber.java.AfterAll;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Properties;

@Slf4j
public class ApiHooks {

    private final TestContext testContext;

    public ApiHooks(TestContext testContext) {
        this.testContext = testContext;
    }

    @Before(order = 0)
    public void beforeScenario(Scenario scenario) {
        MDC.put("scenario", scenario.getName());
        log.info("========== Starting API Scenario: {} ==========", scenario.getName());

        // Pipe masked HTTP request/response logs straight into ExtentReports
        testContext.getRequestSpecManager().attachExtentLogger(scenario::log);
    }

    @After(order = 0)
    public void afterScenario(Scenario scenario) {
        log.info("========== Finished API Scenario: {} [{}] ==========",
                scenario.getName(), scenario.isFailed() ? "FAILED" : "PASSED");
        testContext.reset();
        MDC.remove("scenario");
    }

    @AfterAll
    public static void writeAllureEnvironment() {
        ConfigFileReader cfg = FileReaderManager.getInstance().getConfigReader();
        Path resultsDir = Paths.get(Constant.ALLURE_RESULTS_DIR);
        try {
            Files.createDirectories(resultsDir);
            Properties props = new Properties();
            props.setProperty("Framework", "REST Assured + Cucumber 7 + TestNG");
            props.setProperty("Environment", cfg.getEnvironment());
            props.setProperty("Base.URL", cfg.getBaseUrl());
            props.setProperty("Response.SLA.Ms", String.valueOf(cfg.getResponseSlaMs()));
            props.setProperty("Retry.On.5xx", String.valueOf(cfg.getRetryOn5xxCount()));
            props.setProperty("Schema.Validation", String.valueOf(cfg.isValidateJsonSchema()));
            props.setProperty("Secret.Masking", String.valueOf(cfg.isMaskSensitiveData()));
            props.setProperty("Java.Version", System.getProperty("java.version"));

            try (var out = Files.newOutputStream(resultsDir.resolve("environment.properties"))) {
                props.store(out, "REST Assured API Execution Environment");
            }

            Path categoriesSrc = Paths.get("src/test/resources/categories.json");
            if (Files.exists(categoriesSrc)) {
                Files.copy(categoriesSrc, resultsDir.resolve("categories.json"),
                        StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            log.warn("Could not write Allure metadata files: {}", e.getMessage());
        }
    }

}