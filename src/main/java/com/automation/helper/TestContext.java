package com.automation.helper;

import com.automation.objectmanager.RequestSpecManager;
import com.automation.objectmanager.ServiceManager;
import lombok.Getter;

@Getter
public class TestContext {

    private final ScenarioContext scenarioContext;
    private final RequestSpecManager requestSpecManager;
    private final ServiceManager serviceManager;

    public TestContext() {
        this.scenarioContext = new ScenarioContext();
        this.requestSpecManager = new RequestSpecManager();
        this.serviceManager = new ServiceManager(requestSpecManager);
    }

    public void reset() {
        requestSpecManager.clear();
        scenarioContext.clear();
    }
}