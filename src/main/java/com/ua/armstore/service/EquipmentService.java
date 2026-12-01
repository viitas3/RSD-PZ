package com.ua.armstore.service;

import com.ua.armstore.web.dto.EquipmentCardDto;
import com.ua.armstore.web.dto.EquipmentDetailDto;
import com.ua.armstore.web.dto.EquipmentRequest;

import java.util.List;

public interface EquipmentService {
    /** Перелік; category і hand — необов'язкові фільтри (null або порожньо = усі). */
    List<EquipmentCardDto> findAll(String category, String hand);
    EquipmentDetailDto findById(Long id);
    EquipmentDetailDto create(EquipmentRequest request);
    EquipmentDetailDto update(Long id, EquipmentRequest request);
    void delete(Long id);
}
