package com.automation.objectmanager;

import com.automation.services.AuthService;
import com.automation.services.UserService;

public class ServiceManager {

    private final RequestSpecManager specManager;
    private AuthService authService;
    private UserService userService;

    public ServiceManager(RequestSpecManager specManager) {
        this.specManager = specManager;
    }

    public AuthService getAuthService() {
        if (authService == null) {
            authService = new AuthService(specManager);
        }
        return authService;
    }

    public UserService getUserService() {
        if (userService == null) {
            userService = new UserService(specManager);
        }
        return userService;
    }
}