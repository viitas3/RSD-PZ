package com.ua.armstore.web.dto;

import java.math.BigDecimal;

/**
 * Вхідний DTO для створення (POST) та оновлення (PUT).
 * Без id — його призначає сервер (при створенні) або бере зі шляху (при оновленні).
 */
public record EquipmentRequest(String name, String brand, BigDecimal price,
                               String category, String material, Double weightKg,
                               String imageUrl, String description, String hand) {
}
