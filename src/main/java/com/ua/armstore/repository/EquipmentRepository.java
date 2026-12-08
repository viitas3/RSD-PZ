package com.ua.armstore.repository;

import com.ua.armstore.domain.Equipment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * Контракт сховища (DIP): сервіс залежить саме від цього інтерфейсу.
 * Реалізації: JpaEquipmentRepositoryAdapter (PostgreSQL, @Primary) та
 * InMemoryEquipmentRepository (лише з профілем "inmemory").
 */
public interface EquipmentRepository {
    List<Equipment> findAll();

    /** Фільтр за категорією та/або рукою; null = умова не застосовується. */
    List<Equipment> findByFilters(String category, String hand);

    /** ПЗ 2.3: сторінка з тими ж фільтрами + сортування з Pageable. */
    Page<Equipment> findPage(String category, String hand, Pageable pageable);

    /** ПЗ 2.5: повнотекстовий пошук за словами, від найрелевантнішого. */
    List<Equipment> searchFullText(String query);

    /** ПЗ 2.3 (оглядово): читання SQL-view equipment_budget (спорядження дешевше за 1000). */
    List<Equipment> findBudget();

    /** ПЗ 2.3 (оглядово): виклик збереженої функції count_equipment_by_category. */
    long countByCategory(String category);

    Optional<Equipment> findById(Long id);
    Equipment save(Equipment equipment);
    boolean deleteById(Long id);

    /** Очистити сховище — для автономних інтеграційних тестів (@BeforeEach). */
    void deleteAll();
}
