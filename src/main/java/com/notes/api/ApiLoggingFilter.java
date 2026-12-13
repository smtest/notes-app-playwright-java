package com.notes.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.notes.config.FrameworkConfig;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * RestAssured filter that appends request/response traffic to a log file.
 */
public final class ApiLoggingFilter implements Filter {
    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final DateTimeFormatter TIMESTAMP =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
    private static final Object LOCK = new Object();

    @Override
    public Response filter(FilterableRequestSpecification requestSpec,
                           FilterableResponseSpecification responseSpec,
                           FilterContext ctx) {
        Response response = ctx.next(requestSpec, responseSpec);
        writeEntry(requestSpec, response);
        return response;
    }

    private static void writeEntry(FilterableRequestSpecification request, Response response) {
        StringBuilder entry = new StringBuilder();
        entry.append("========== ").append(TIMESTAMP.format(LocalDateTime.now())).append(" ==========\n");
        entry.append("METHOD : ").append(request.getMethod()).append('\n');
        entry.append("URL    : ").append(request.getURI()).append('\n');

        String requestBody = extractRequestBody(request);
        if (requestBody != null && !requestBody.isBlank()) {
            entry.append("REQUEST BODY:\n").append(requestBody).append('\n');
        } else {
            entry.append("REQUEST BODY: (none)\n");
        }

        entry.append("STATUS : ").append(response.statusCode()).append('\n');
        entry.append("RESPONSE BODY:\n").append(response.asString()).append('\n');
        entry.append('\n');

        Path logFile = Path.of(FrameworkConfig.apiLogFile());
        synchronized (LOCK) {
            try {
                Path parent = logFile.getParent();
                if (parent != null) {
                    Files.createDirectories(parent);
                }
                Files.writeString(
                        logFile,
                        entry.toString(),
                        StandardCharsets.UTF_8,
                        StandardOpenOption.CREATE,
                        StandardOpenOption.APPEND);
            } catch (IOException e) {
                System.err.println("Failed to write API log to " + logFile.toAbsolutePath() + ": " + e.getMessage());
            }
        }
    }

    private static String extractRequestBody(FilterableRequestSpecification request) {
        Object body = request.getBody();
        if (body != null) {
            return stringify(body);
        }

        Map<String, String> formParams = request.getFormParams();
        if (formParams != null && !formParams.isEmpty()) {
            return stringify(formParams);
        }

        return null;
    }

    private static String stringify(Object value) {
        if (value instanceof String text) {
            return text;
        }
        try {
            return MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(value);
        } catch (JsonProcessingException e) {
            return String.valueOf(value);
        }
    }
}
