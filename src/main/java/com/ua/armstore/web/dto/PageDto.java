package com.ua.armstore.web.dto;

import java.util.List;

/**
 * Сторінка результатів для клієнта (ПЗ 2.3).
 * Назовні віддаємо цей вузький record, а не весь Spring-тип Page (у ньому багато службових полів).
 *
 * @param content       елементи поточної сторінки
 * @param page          номер сторінки (з 0)
 * @param size          розмір сторінки
 * @param totalElements загальна кількість елементів (Page рахує окремим count-запитом)
 * @param totalPages    загальна кількість сторінок
 */
public record PageDto<T>(List<T> content, int page, int size, long totalElements, int totalPages) {
}
