package com.automation.services;

import com.automation.helper.Constant;
import com.automation.objectmanager.RequestSpecManager;
import io.restassured.response.Response;

public class UserService extends BaseService {

    public UserService(RequestSpecManager specManager) {
        super(specManager);
    }

    public Response getCurrentUser(String bearerToken) {
        return getWithBearerToken(Constant.AUTH_ME_ENDPOINT, bearerToken);
    }
}