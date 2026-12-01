package com.ua.armstore.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

/**
 * Вхідний DTO для створення (POST) та оновлення (PUT).
 * Без id — його призначає сервер. Правила перевіряються завдяки @Valid у контролері;
 * порушення → 400 з переліком проблем (GlobalExceptionHandler).
 */
public record EquipmentRequest(
        @NotBlank(message = "назва обов'язкова") String name,
        @NotBlank(message = "бренд обов'язковий") String brand,
        @NotNull(message = "ціна обов'язкова")
        @Positive(message = "ціна має бути додатною") BigDecimal price,
        @NotBlank(message = "категорія обов'язкова") String category,
        String material,
        @PositiveOrZero(message = "вага не може бути від'ємною") Double weightKg,
        String imageUrl,
        String description,
        String hand) {
}
