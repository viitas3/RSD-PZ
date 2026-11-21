package com.ua.armstore.service;

import com.ua.armstore.web.dto.EquipmentCardDto;
import com.ua.armstore.web.dto.EquipmentDetailDto;

import java.util.List;

public interface EquipmentService {
    List<EquipmentCardDto> findAll();
    EquipmentDetailDto findById(Long id);
}
