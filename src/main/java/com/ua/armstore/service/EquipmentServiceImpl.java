package com.ua.armstore.service;

import com.ua.armstore.domain.Equipment;
import com.ua.armstore.exception.EquipmentNotFoundException;
import com.ua.armstore.repository.EquipmentRepository;
import com.ua.armstore.service.mapper.EquipmentMapper;
import com.ua.armstore.web.dto.EquipmentCardDto;
import com.ua.armstore.web.dto.EquipmentDetailDto;
import com.ua.armstore.web.dto.EquipmentRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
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
    public EquipmentDetailDto create(EquipmentRequest request) {
        Equipment equipment = mapper.toDomain(request);
        equipment.setId(null);                       // id призначить репозиторій
        return mapper.toDetail(repository.save(equipment));
    }

    @Override
    public EquipmentDetailDto update(Long id, EquipmentRequest request) {
        repository.findById(id)
                .orElseThrow(() -> new EquipmentNotFoundException(id));   // 404, якщо немає
        Equipment equipment = mapper.toDomain(request);
        equipment.setId(id);                         // той самий id
        return mapper.toDetail(repository.save(equipment));
    }

    @Override
    public void delete(Long id) {
        if (!repository.deleteById(id)) {
            throw new EquipmentNotFoundException(id);
        }
    }
}
