package com.automation.services;

import com.automation.datareader.ConfigFileReader;
import com.automation.objectmanager.FileReaderManager;
import com.automation.objectmanager.RequestSpecManager;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.Response;

import static org.hamcrest.Matchers.lessThan;

public abstract class BaseService {

    protected final RequestSpecManager specManager;
    protected final ConfigFileReader config = FileReaderManager.getInstance().getConfigReader();

    protected BaseService(RequestSpecManager specManager) {
        this.specManager = specManager;
    }

    protected Response post(String endpoint, Object body) {
        Response response = specManager.createSpec()
                .body(body)
                .when()
                .post(endpoint)
                .then()
                .extract()
                .response();
        specManager.setLastResponse(response);
        return response;
    }

    protected Response getWithBearerToken(String endpoint, String bearerToken) {
        Response response = specManager.createAuthSpec(bearerToken)
                .when()
                .get(endpoint)
                .then()
                .extract()
                .response();
        specManager.setLastResponse(response);
        return response;
    }

    public void validateSchema(Response response, String classpathSchema) {
        if (!config.isValidateJsonSchema()) {
            return;
        }
        response.then().assertThat()
                .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(classpathSchema));
    }

    public void validateSla(Response response) {
        response.then().assertThat().time(lessThan(config.getResponseSlaMs()));
    }
}