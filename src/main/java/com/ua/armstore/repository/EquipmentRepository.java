package com.ua.armstore.repository;

import com.ua.armstore.domain.Equipment;

import java.util.List;
import java.util.Optional;

public interface EquipmentRepository {
    List<Equipment> findAll();
    /** Фільтр за категорією та/або рукою; null = умова не застосовується. */
    List<Equipment> findByFilters(String category, String hand);
    Optional<Equipment> findById(Long id);
    Equipment save(Equipment equipment);
    boolean deleteById(Long id);

    /** Очистити сховище — для автономних інтеграційних тестів (@BeforeEach). */
    void deleteAll();
}
