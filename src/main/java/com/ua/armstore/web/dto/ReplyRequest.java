package com.ua.armstore.web.dto;

import jakarta.validation.constraints.NotBlank;

/** Вхідний DTO відповіді на відгук. */
public record ReplyRequest(
        @NotBlank(message = "автор обов'язковий") String author,
        @NotBlank(message = "текст відповіді обов'язковий") String text) {
}
