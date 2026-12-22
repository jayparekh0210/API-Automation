package com.automation.filters;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.http.Header;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;
import java.util.function.Consumer;
import java.util.regex.Pattern;

@Slf4j
public class ExtentLoggingFilter implements Filter {

    private static final Pattern PASSWORD_JSON_PATTERN =
            Pattern.compile("(\"password\"\s*:\s*\")([^\"]*)(\")", Pattern.CASE_INSENSITIVE);

    private final boolean maskSensitiveData;
    private final Consumer<String> extentLogger;

    public ExtentLoggingFilter(boolean maskSensitiveData, Consumer<String> extentLogger) {
        this.maskSensitiveData = maskSensitiveData;
        this.extentLogger = extentLogger;
    }

    @Override
    public Response filter(FilterableRequestSpecification req,
                           FilterableResponseSpecification res,
                           FilterContext ctx) {
        Response response = ctx.next(req, res);

        StringBuilder sb = new StringBuilder();
        sb.append("REQUEST: ").append(req.getMethod()).append(" ").append(req.getURI()).append("\n");

        if (req.getHeaders() != null && req.getHeaders().size() > 0) {
            sb.append("Headers:\n");
            for (Header h : req.getHeaders()) {
                sb.append("  ").append(h.getName()).append(": ")
                        .append(maskHeader(h.getName(), h.getValue())).append("\n");
            }
        }

        if (req.getBody() != null) {
            sb.append(maskBody(Objects.toString(req.getBody(), ""))).append("\n");
        }

        sb.append("RESPONSE: ").append(response.getStatusCode())
                .append(" (").append(response.getTime()).append(" ms)\n");

        String body = response.getBody() != null ? response.getBody().asPrettyString() : "";
        if (!body.isBlank()) {
            sb.append("Response Body:\n").append(maskResponseTokens(body));
        }

        String formatted = sb.toString();
        log.info("{} {} -> {} ({} ms)",
                req.getMethod(), req.getURI(), response.getStatusCode(), response.getTime());

        if (extentLogger != null) {
            extentLogger.accept(formatted);
        }
        return response;
    }

    private String maskHeader(String name, String value) {
        if (!maskSensitiveData || value == null) {
            return value;
        }
        if ("authorization".equalsIgnoreCase(name)) {
            if (value.length() > 16) {
                return "Bearer ****..." + value.substring(value.length() - 4);
            }
            return "Bearer ****";
        }
        return value;
    }

    private String maskBody(String body) {
        if (!maskSensitiveData || body == null) {
            return body;
        }
        return PASSWORD_JSON_PATTERN.matcher(body).replaceAll("$1****$3");
    }

    private String maskResponseTokens(String body) {
        if (!maskSensitiveData || body == null) {
            return body;
        }
        return body
                .replaceAll("(\"accessToken\"\s*:\s*\")([^\"]{6})[^\"]*([^\"]{4})(\")", "$1$2****$3$4")
                .replaceAll("(\"refreshToken\"\s*:\s*\")([^\"]{6})[^\"]*([^\"]{4})(\")", "$1$2****$3$4");
    }
}