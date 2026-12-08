package com.ua.armstore.service;

import com.ua.armstore.domain.Equipment;
import com.ua.armstore.exception.EquipmentNotFoundException;
import com.ua.armstore.repository.EquipmentRepository;
import com.ua.armstore.service.mapper.EquipmentMapper;
import com.ua.armstore.web.dto.CategoryCountDto;
import com.ua.armstore.web.dto.EquipmentCardDto;
import com.ua.armstore.web.dto.EquipmentDetailDto;
import com.ua.armstore.web.dto.EquipmentRequest;
import com.ua.armstore.web.dto.PageDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * ПЗ 2.3: @Transactional(readOnly = true) на класі — кожен метод виконується в транзакції лише
 * для читання (Hibernate не відстежує змін, швидше). Методи, що змінюють дані, — @Transactional.
 */
@Service
@Transactional(readOnly = true)
public class EquipmentServiceImpl implements EquipmentService {

    private final EquipmentRepository repository;
    private final EquipmentMapper mapper;

    public EquipmentServiceImpl(EquipmentRepository repository, EquipmentMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public List<EquipmentCardDto> findAll(String category, String hand) {
        String cat = blankToNull(category);
        String h = blankToNull(hand);
        List<Equipment> items = (cat == null && h == null)
                ? repository.findAll()
                : repository.findByFilters(cat, h);
        return items.stream().map(mapper::toCard).toList();
    }

    @Override
    public PageDto<EquipmentCardDto> findPage(String category, String hand, Pageable pageable) {
        Page<Equipment> page = repository.findPage(blankToNull(category), blankToNull(hand), pageable);
        List<EquipmentCardDto> content = page.getContent().stream().map(mapper::toCard).toList();
        return new PageDto<>(content, page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages());
    }

    @Override
    public List<EquipmentCardDto> search(String query) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        return repository.searchFullText(query.trim()).stream().map(mapper::toCard).toList();
    }

    @Override
    public List<EquipmentCardDto> findBudget() {
        return repository.findBudget().stream().map(mapper::toCard).toList();
    }

    @Override
    public CategoryCountDto countByCategory(String category) {
        return new CategoryCountDto(category, repository.countByCategory(category));
    }

    private static String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s;
    }

    @Override
    public EquipmentDetailDto findById(Long id) {
        Equipment equipment = repository.findById(id)
                .orElseThrow(() -> new EquipmentNotFoundException(id));
        return mapper.toDetail(equipment);
    }

    @Override
    @Transactional
    public EquipmentDetailDto create(EquipmentRequest request) {
        Equipment equipment = mapper.toDomain(request);
        equipment.setId(null);                       // id призначить репозиторій
        return mapper.toDetail(repository.save(equipment));
    }

    @Override
    @Transactional
    public EquipmentDetailDto update(Long id, EquipmentRequest request) {
        repository.findById(id)
                .orElseThrow(() -> new EquipmentNotFoundException(id));   // 404, якщо немає
        Equipment equipment = mapper.toDomain(request);
        equipment.setId(id);                         // той самий id
        return mapper.toDetail(repository.save(equipment));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!repository.deleteById(id)) {
            throw new EquipmentNotFoundException(id);
        }
    }
}
