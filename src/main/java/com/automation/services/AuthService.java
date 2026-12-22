package com.automation.services;

import com.automation.helper.Constant;
import com.automation.models.LoginRequest;
import com.automation.objectmanager.RequestSpecManager;
import io.restassured.response.Response;

public class AuthService extends BaseService {

    public AuthService(RequestSpecManager specManager) {
        super(specManager);
    }

    public Response login(String username, String password) {
        LoginRequest payload = LoginRequest.builder()
                .username(username)
                .password(password)
                .expiresInMins(30)
                .build();
        return post(Constant.AUTH_LOGIN_ENDPOINT, payload);
    }

    public Response login(LoginRequest payload) {
        return post(Constant.AUTH_LOGIN_ENDPOINT, payload);
    }
}