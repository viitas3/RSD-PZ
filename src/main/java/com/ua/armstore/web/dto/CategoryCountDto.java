package com.ua.armstore.web.dto;

/** Результат збереженої функції count_equipment_by_category. */
public record CategoryCountDto(String category, long count) {
}
