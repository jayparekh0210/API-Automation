package com.automation.datareader;

import com.automation.helper.EncodeDecode;
import com.automation.helper.FrameworkConfig;
import org.aeonbits.owner.ConfigFactory;

import java.security.InvalidParameterException;

public class ConfigFileReader {

    private final FrameworkConfig config;
    private final EncodeDecode encodeDecode;

    public ConfigFileReader() {
        this.config = ConfigFactory.create(FrameworkConfig.class);
        this.encodeDecode = new EncodeDecode();
    }

    public String getEnvironment() {
        return config.environment();
    }

    public String getBaseUrl() {
        String url = config.baseUrl();
        if (url == null || url.isBlank()) {
            throw new InvalidParameterException(
                    getEnvironment() + ".baseUrl is missing in src/test/resources/config/config.properties");
        }
        return url;
    }

    public int getTimeoutMs() {
        return Math.max(1000, config.timeoutMs());
    }

    public long getResponseSlaMs() {
        return Math.max(500, config.responseSlaMs());
    }

    public int getRetryOn5xxCount() {
        return Math.max(0, config.retryOn5xxCount());
    }

    public boolean isMaskSensitiveData() {
        return config.maskSensitiveData();
    }

    public boolean isValidateJsonSchema() {
        return config.validateJsonSchema();
    }

    public int getParallelThreads() {
        return Math.max(1, config.parallelThreads());
    }

    public String getAuthUsername() {
        return config.authUsername();
    }

    public String getAuthPassword() {
        return config.authPassword();
    }

    public String decodeSecret(String encoded) {
        return encodeDecode.getDecodedString(encoded);
    }
}