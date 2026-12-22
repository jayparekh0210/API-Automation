package com.automation.objectmanager;

import com.automation.datareader.ConfigFileReader;
import com.automation.filters.ExtentLoggingFilter;
import com.automation.filters.RetryOn5xxFilter;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.function.Consumer;

public class RequestSpecManager {

    private final ConfigFileReader config = FileReaderManager.getInstance().getConfigReader();
    private final ThreadLocal<Consumer<String>> extentLoggerTL = new ThreadLocal<>();
    private final ThreadLocal<Response> lastResponseTL = new ThreadLocal<>();

    public void attachExtentLogger(Consumer<String> logger) {
        extentLoggerTL.set(logger);
    }

    public RequestSpecification createSpec() {
        int timeoutMs = config.getTimeoutMs();

        RestAssuredConfig raConfig = RestAssuredConfig.config()
                .httpClient(HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", timeoutMs)
                        .setParam("http.socket.timeout", timeoutMs));

        return RestAssured.given()
                .config(raConfig)
                .baseUri(config.getBaseUrl())
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON)
                .filter(new RetryOn5xxFilter(config.getRetryOn5xxCount()))
                .filter(new AllureRestAssured())
                .filter(new ExtentLoggingFilter(config.isMaskSensitiveData(), extentLoggerTL.get()));
    }

    public RequestSpecification createAuthSpec(String bearerToken) {
        RequestSpecification spec = createSpec();
        if (bearerToken != null && !bearerToken.isBlank()) {
            spec.header("Authorization", "Bearer " + bearerToken);
        }
        return spec;
    }

    public void setLastResponse(Response response) {
        lastResponseTL.set(response);
    }

    public Response getLastResponse() {
        return lastResponseTL.get();
    }

    public void clear() {
        extentLoggerTL.remove();
        lastResponseTL.remove();
    }
}