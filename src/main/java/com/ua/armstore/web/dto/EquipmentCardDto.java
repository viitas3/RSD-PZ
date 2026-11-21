package com.ua.armstore.web.dto;

import java.math.BigDecimal;

/** Картка товару для переліку — мінімум полів. */
public record EquipmentCardDto(Long id, String name, String brand,
                               BigDecimal price, String imageUrl) {
}
