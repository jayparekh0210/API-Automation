package com.automation.filters;

import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import lombok.extern.slf4j.Slf4j;

import java.util.Set;

@Slf4j
public class RetryOn5xxFilter implements Filter {

    private static final Set<Integer> RETRYABLE_STATUSES = Set.of(502, 503, 504);
    private final int maxRetries;

    public RetryOn5xxFilter(int maxRetries) {
        this.maxRetries = Math.max(0, maxRetries);
    }

    @Override
    public Response filter(FilterableRequestSpecification req,
                           FilterableResponseSpecification res,
                           FilterContext ctx) {
        Response response = ctx.next(req, res);
        int attempt = 0;

        while (attempt < maxRetries && RETRYABLE_STATUSES.contains(response.getStatusCode())) {
            attempt++;
            log.warn("Transient HTTP {} for {} {} — retry {}/{}",
                    response.getStatusCode(), req.getMethod(), req.getURI(), attempt, maxRetries);
            try {
                Thread.sleep(400L * attempt);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                break;
            }
            response = ctx.next(req, res);
        }

        return response;
    }
}