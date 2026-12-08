package com.ua.armstore.repository.jpa;

import com.ua.armstore.domain.Equipment;
import com.ua.armstore.repository.EquipmentRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * АДАПТЕР (ПЗ 2.3): реалізує наш інтерфейс EquipmentRepository, делегуючи виклики
 * у Spring Data EquipmentJpaRepository.
 *
 * @Primary — якщо бінів EquipmentRepository кілька, Spring підставляє саме цей.
 * Сервіс і контролер про заміну сховища не знають: вони залежать від інтерфейсу (DIP).
 */
@Repository
@Primary
public class JpaEquipmentRepositoryAdapter implements EquipmentRepository {

    private final EquipmentJpaRepository jpa;

    public JpaEquipmentRepositoryAdapter(EquipmentJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public List<Equipment> findAll() {
        return jpa.findAllByOrderByIdAsc();
    }

    @Override
    public List<Equipment> findByFilters(String category, String hand) {
        return jpa.findByFilters(lower(category), lower(hand));
    }

    @Override
    public Page<Equipment> findPage(String category, String hand, Pageable pageable) {
        return jpa.findPage(lower(category), lower(hand), pageable);
    }

    @Override
    public List<Equipment> searchFullText(String query) {
        return jpa.searchFullText(query);
    }

    @Override
    public List<Equipment> findBudget() {
        return jpa.findBudgetView();
    }

    @Override
    public long countByCategory(String category) {
        return jpa.countByCategoryFunction(category);
    }

    @Override
    public Optional<Equipment> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public Equipment save(Equipment equipment) {
        return jpa.save(equipment);
    }

    @Override
    public boolean deleteById(Long id) {
        if (!jpa.existsById(id)) {
            return false;
        }
        jpa.deleteById(id);
        return true;
    }

    @Override
    public void deleteAll() {
        jpa.deleteAll();
    }

    private static String lower(String value) {
        return value == null ? null : value.toLowerCase();
    }
}
