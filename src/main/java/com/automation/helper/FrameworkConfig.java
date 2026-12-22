package com.automation.helper;

import org.aeonbits.owner.Config;

import static com.automation.helper.Constant.*;

@Config.LoadPolicy(Config.LoadType.MERGE)
@Config.Sources({
        SYSTEM_PROPS,
        SYSTEM_ENV,
        CONFIG_FILE_PATH
})
public interface FrameworkConfig extends Config {

    @DefaultValue("acceptance")
    String environment();

    @Key("${environment}.baseUrl")
    String baseUrl();

    @DefaultValue("15000")
    int timeoutMs();

    @DefaultValue("3000")
    long responseSlaMs();

    @DefaultValue("1")
    int retryOn5xxCount();

    @DefaultValue("true")
    boolean maskSensitiveData();

    @DefaultValue("true")
    boolean validateJsonSchema();

    @DefaultValue("2")
    int parallelThreads();

    @Key("auth.username")
    @DefaultValue("emilys")
    String authUsername();

    @Key("auth.password")
    @DefaultValue("emilyspass")
    String authPassword();
}