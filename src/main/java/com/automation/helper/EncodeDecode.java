package com.automation.helper;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Objects;

public class EncodeDecode {

    public String getEncodedString(String value) {
        Objects.requireNonNull(value, "Value to encode must not be null");
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    public String getDecodedString(String encodedValue) {
        Objects.requireNonNull(encodedValue, "Value to decode must not be null");
        byte[] decoded = Base64.getDecoder().decode(encodedValue);
        return new String(decoded, StandardCharsets.UTF_8);
    }
}