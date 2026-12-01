package com.ua.armstore.repository;

import com.ua.armstore.domain.Equipment;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryEquipmentRepository implements EquipmentRepository {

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
