package com.ua.armstore.service;

import com.ua.armstore.domain.Equipment;
import com.ua.armstore.exception.EquipmentNotFoundException;
import com.ua.armstore.repository.EquipmentRepository;
import com.ua.armstore.service.mapper.EquipmentMapper;
import com.ua.armstore.web.dto.EquipmentCardDto;
import com.ua.armstore.web.dto.EquipmentDetailDto;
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
    public List<EquipmentCardDto> findAll() {
        return repository.findAll().stream().map(mapper::toCard).toList();
    }

    @Override
    public EquipmentDetailDto findById(Long id) {
        Equipment equipment = repository.findById(id)
                .orElseThrow(() -> new EquipmentNotFoundException(id));
        return mapper.toDetail(equipment);
    }
}
