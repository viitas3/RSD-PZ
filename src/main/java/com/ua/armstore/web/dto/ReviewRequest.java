package com.ua.armstore.web.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/** Вхідний DTO відгуку. Порушення правил → 400 через GlobalExceptionHandler. */
public record ReviewRequest(
        @NotBlank(message = "автор обов'язковий") String author,
        @Min(value = 1, message = "оцінка від 1 до 5") @Max(value = 5, message = "оцінка від 1 до 5") int rating,
        @NotBlank(message = "текст відгуку обов'язковий") String text,
        String usedFor) {
}
