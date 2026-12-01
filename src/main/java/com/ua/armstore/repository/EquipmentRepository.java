package com.ua.armstore.repository;

import com.ua.armstore.domain.Equipment;

import java.util.List;
import java.util.Optional;

public interface EquipmentRepository {
    List<Equipment> findAll();
    List<Equipment> findByCategory(String category);
    Optional<Equipment> findById(Long id);
    Equipment save(Equipment equipment);
    boolean deleteById(Long id);

    /** Очистити сховище — для автономних інтеграційних тестів (@BeforeEach). */
    void deleteAll();
}
