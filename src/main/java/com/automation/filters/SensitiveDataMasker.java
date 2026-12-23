package com.automation.filters;

import java.util.regex.Pattern;

final class SensitiveDataMasker {

    private static final Pattern SENSITIVE_JSON_FIELD_PATTERN = Pattern.compile(
            "(\"(?:password|accessToken|refreshToken|ssn|cardNumber|iban|ein)\"\\s*:\\s*\")[^\"]*(\")",
            Pattern.CASE_INSENSITIVE);

    private SensitiveDataMasker() {
    }

    static String maskJson(String body) {
        return SENSITIVE_JSON_FIELD_PATTERN.matcher(body).replaceAll("$1****$2");
    }
}
