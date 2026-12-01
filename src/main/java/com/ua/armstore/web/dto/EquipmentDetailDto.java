package com.ua.armstore.web.dto;

import java.math.BigDecimal;

/** Повна інформація для сторінки товару. */
public record EquipmentDetailDto(Long id, String name, String brand, BigDecimal price,
                                 String category, String material, Double weightKg,
                                 String imageUrl, String description, String hand) {
}
