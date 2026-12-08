package com.ua.armstore.repository;

import com.ua.armstore.domain.Equipment;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Сховище в пам'яті з Модуля 1. ПЗ 2.3: лишається, але створюється ЛИШЕ з профілем "inmemory"
 * (--spring.profiles.active=inmemory). За замовчуванням працює JPA-адаптер на PostgreSQL.
 */
@Repository
@Profile("inmemory")
public class InMemoryEquipmentRepository implements EquipmentRepository {

    private static final BigDecimal BUDGET_LIMIT = new BigDecimal("1000");

    private final Map<Long, Equipment> storage = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    @Override
    public List<Equipment> findAll() {
        return storage.values().stream()
                .sorted(Comparator.comparing(Equipment::getId))
                .toList();
    }

    @Override
    public List<Equipment> findByFilters(String category, String hand) {
        return storage.values().stream()
                .filter(e -> category == null || category.equalsIgnoreCase(e.getCategory()))
                .filter(e -> hand == null || hand.equalsIgnoreCase(e.getHand()))
                .sorted(Comparator.comparing(Equipment::getId))
                .toList();
    }

    /** Спрощена пагінація в пам'яті (без сортування з Pageable — лише за id). */
    @Override
    public Page<Equipment> findPage(String category, String hand, Pageable pageable) {
        List<Equipment> all = findByFilters(category, hand);
        int from = (int) Math.min(pageable.getOffset(), all.size());
        int to = Math.min(from + pageable.getPageSize(), all.size());
        return new PageImpl<>(all.subList(from, to), pageable, all.size());
    }

    /** Спрощений пошук у пам'яті: усі слова запиту мають бути словами з назви/бренду/опису. */
    @Override
    public List<Equipment> searchFullText(String query) {
        List<String> words = java.util.Arrays.stream(query.toLowerCase().split("[^\\p{L}\\p{N}]+"))
                .filter(w -> !w.isBlank()).toList();
        return storage.values().stream()
                .filter(e -> {
                    String text = (e.getName() + " " + e.getBrand() + " " + e.getDescription()).toLowerCase();
                    List<String> tokens = java.util.Arrays.asList(text.split("[^\\p{L}\\p{N}]+"));
                    return !words.isEmpty() && tokens.containsAll(words);
                })
                .sorted(Comparator.comparing(Equipment::getId))
                .toList();
    }

    /** У пам'яті VIEW немає — імітуємо ту саму умову (ціна < 1000). */
    @Override
    public List<Equipment> findBudget() {
        return storage.values().stream()
                .filter(e -> e.getPrice() != null && e.getPrice().compareTo(BUDGET_LIMIT) < 0)
                .sorted(Comparator.comparing(Equipment::getPrice))
                .toList();
    }

    /** У пам'яті функції БД немає — рахуємо тут. */
    @Override
    public long countByCategory(String category) {
        return storage.values().stream()
                .filter(e -> category != null && category.equalsIgnoreCase(e.getCategory()))
                .count();
    }

    @Override
    public Optional<Equipment> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public Equipment save(Equipment equipment) {
        if (equipment.getId() == null) {
            equipment.setId(sequence.incrementAndGet());
        }
        storage.put(equipment.getId(), equipment);
        return equipment;
    }

    @Override
    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }

    @Override
    public void deleteAll() {
        storage.clear();
    }
}
