package com.automation.filters;

import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class SensitiveDataMaskerTest {

    @Test
    public void masksCredentialsTokensAndPersonalFinancialData() {
        String json = """
                {
                  "password": "secret",
                  "accessToken" : "access-token",
                  "refreshToken": "refresh-token",
                  "ssn": "123-45-6789",
                  "bank": {
                    "cardNumber": "4111111111111111",
                    "iban": "GB82WEST12345698765432",
                    "ein": "12-3456789"
                  },
                  "username": "emilys"
                }
                """;

        String masked = SensitiveDataMasker.maskJson(json);

        assertThat(masked)
                .contains("\"password\": \"****\"")
                .contains("\"accessToken\" : \"****\"")
                .contains("\"refreshToken\": \"****\"")
                .contains("\"ssn\": \"****\"")
                .contains("\"cardNumber\": \"****\"")
                .contains("\"iban\": \"****\"")
                .contains("\"ein\": \"****\"")
                .contains("\"username\": \"emilys\"")
                .doesNotContain("secret", "access-token", "refresh-token",
                        "123-45-6789", "4111111111111111", "GB82WEST12345698765432",
                        "12-3456789");
    }
}
