package com.automation.stepdefinition;

import com.automation.enums.ContextKey;
import com.automation.helper.Constant;
import com.automation.helper.TestContext;
import com.automation.models.ErrorResponse;
import com.automation.models.LoginRequest;
import com.automation.models.LoginResponse;
import com.automation.models.UserResponse;
import com.automation.services.AuthService;
import com.automation.services.UserService;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import org.assertj.core.api.SoftAssertions;

import static org.assertj.core.api.Assertions.assertThat;

public class AuthApiStepDefinition {

    private final TestContext testContext;
    private final AuthService authService;
    private final UserService userService;

    public AuthApiStepDefinition(TestContext testContext) {
        this.testContext = testContext;
        this.authService = testContext.getServiceManager().getAuthService();
        this.userService = testContext.getServiceManager().getUserService();
    }

    @When("user sends login request with username {string} and password {string}")
    public void userSendsLoginRequest(String username, String password) {
        Response response = authService.login(username, password);
        testContext.getScenarioContext().setContext(ContextKey.LAST_RESPONSE, response);
        testContext.getScenarioContext().setContext(ContextKey.AUTHENTICATED_USERNAME, username);
    }

    @When("user sends login request with username {string} and missing password")
    public void userSendsLoginRequestWithMissingPassword(String username) {
        LoginRequest payload = LoginRequest.builder()
                .username(username)
                .build();
        Response response = authService.login(payload);
        testContext.getScenarioContext().setContext(ContextKey.LAST_RESPONSE, response);
    }

    @Given("user has authenticated successfully with username {string} and password {string}")
    public void userHasAuthenticatedSuccessfully(String username, String password) {
        Response response = authService.login(username, password);
        assertThat(response.getStatusCode())
                .as("Prerequisite login should return HTTP 200")
                .isEqualTo(200);

        LoginResponse loginResponse = response.as(LoginResponse.class);
        assertThat(loginResponse.getAccessToken())
                .as("Extracted JWT accessToken must not be blank")
                .isNotBlank();

        testContext.getScenarioContext().setContext(ContextKey.ACCESS_TOKEN, loginResponse.getAccessToken());
        testContext.getScenarioContext().setContext(ContextKey.REFRESH_TOKEN, loginResponse.getRefreshToken());
        testContext.getScenarioContext().setContext(ContextKey.AUTHENTICATED_USERNAME, loginResponse.getUsername());
    }

    @When("user calls protected profile endpoint with stored access token")
    public void userCallsProfileWithStoredToken() {
        String token = testContext.getScenarioContext().getContext(ContextKey.ACCESS_TOKEN, String.class);
        assertThat(token).as("Access token must be present in ScenarioContext").isNotBlank();

        Response response = userService.getCurrentUser(token);
        testContext.getScenarioContext().setContext(ContextKey.LAST_RESPONSE, response);
    }

    @When("user calls protected profile endpoint with bearer token {string}")
    public void userCallsProfileWithCustomToken(String token) {
        Response response = userService.getCurrentUser(token);
        testContext.getScenarioContext().setContext(ContextKey.LAST_RESPONSE, response);
    }

    @When("user calls protected profile endpoint without authorization header")
    public void userCallsProfileWithoutAuthHeader() {
        Response response = userService.getCurrentUser(null);
        testContext.getScenarioContext().setContext(ContextKey.LAST_RESPONSE, response);
    }

    @Then("API response status code should be {int}")
    public void responseStatusCodeShouldBe(int expectedStatus) {
        Response response = getLastResponse();
        assertThat(response.getStatusCode())
                .as("Expected HTTP %d but got %d — body: %s",
                        expectedStatus, response.getStatusCode(), response.getBody().asString())
                .isEqualTo(expectedStatus);
    }

    @And("response time should be within configured SLA")
    public void responseTimeShouldBeWithinSla() {
        authService.validateSla(getLastResponse());
    }

    @And("login response should contain valid tokens and match schema")
    public void verifyValidLoginResponse() {
        Response response = getLastResponse();
        authService.validateSchema(response, Constant.AUTH_LOGIN_SCHEMA);

        LoginResponse body = response.as(LoginResponse.class);
        String expectedUsername = testContext.getScenarioContext()
                .getContext(ContextKey.AUTHENTICATED_USERNAME, String.class);

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(body.getId()).as("user id").isNotNull().isPositive();
        softly.assertThat(body.getUsername()).as("username").isEqualTo(expectedUsername);
        softly.assertThat(body.getEmail()).as("email").contains("@");
        softly.assertThat(body.getAccessToken()).as("accessToken").isNotBlank();
        softly.assertThat(body.getRefreshToken()).as("refreshToken").isNotBlank();
        softly.assertAll();

        testContext.getScenarioContext().setContext(ContextKey.ACCESS_TOKEN, body.getAccessToken());
    }

    @And("error response message should contain {string} and contain no token")
    public void verifyErrorResponse(String expectedMessage) {
        Response response = getLastResponse();
        ErrorResponse error = response.as(ErrorResponse.class);

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(error.getMessage())
                .as("error message")
                .isNotBlank()
                .containsIgnoringCase(expectedMessage);
        softly.assertThat(response.jsonPath().getString("accessToken"))
                .as("accessToken must not be issued on error")
                .isNull();
        softly.assertAll();
    }

    @And("user profile response should match authenticated user and schema")
    public void verifyUserProfileResponse() {
        Response response = getLastResponse();
        userService.validateSchema(response, Constant.USER_PROFILE_SCHEMA);

        UserResponse profile = response.as(UserResponse.class);
        String expectedUsername = testContext.getScenarioContext()
                .getContext(ContextKey.AUTHENTICATED_USERNAME, String.class);

        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(profile.getId()).as("profile id").isNotNull().isPositive();
        softly.assertThat(profile.getUsername()).as("profile username").isEqualTo(expectedUsername);
        softly.assertThat(profile.getEmail()).as("profile email").isNotBlank().contains("@");
        softly.assertAll();
    }

    private Response getLastResponse() {
        Response response = testContext.getScenarioContext().getContext(ContextKey.LAST_RESPONSE, Response.class);
        assertThat(response).as("No API response captured in ScenarioContext").isNotNull();
        return response;
    }
}