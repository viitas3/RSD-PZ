package com.ua.armstore.exception;

/**
 * Товар за id не знайдено.
 * @ResponseStatus прибрано (ПЗ 1.5): статус 404 і структуроване тіло тепер формує
 * GlobalExceptionHandler.
 */
public class EquipmentNotFoundException extends RuntimeException {
    public EquipmentNotFoundException(Long id) {
        super("Спорядження з id=" + id + " не знайдено");
    }
}
