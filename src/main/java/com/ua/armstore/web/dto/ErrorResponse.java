package com.ua.armstore.web.dto;

import java.util.List;

/** Єдиний формат тіла помилки для всього API. */
public record ErrorResponse(int status, String error, String message, List<String> details) {

    public ErrorResponse(int status, String error, String message) {
        this(status, error, message, List.of());
    }
}
