package com.automation.helper;

public final class Constant {
    public static final String SYSTEM_PROPS = "system:properties";
    public static final String SYSTEM_ENV = "system:env";
    public static final String CONFIG_FILE_PATH = "file:${user.dir}/src/test/resources/config/config.properties";

    public static final String AUTH_LOGIN_ENDPOINT = "/auth/login";
    public static final String AUTH_ME_ENDPOINT = "/auth/me";

    public static final String AUTH_LOGIN_SCHEMA = "schemas/auth-login-schema.json";
    public static final String USER_PROFILE_SCHEMA = "schemas/user-profile-schema.json";

    public static final String ALLURE_RESULTS_DIR = "target/allure-results";

    private Constant() {
        // Prevent instantiation
    }
}