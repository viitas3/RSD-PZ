package com.ua.armstore.service.mapper;

import com.ua.armstore.domain.Equipment;
import com.ua.armstore.web.dto.EquipmentCardDto;
import com.ua.armstore.web.dto.EquipmentDetailDto;
import org.springframework.stereotype.Component;

@Component
public class EquipmentMapper {

    public EquipmentCardDto toCard(Equipment e) {
        return new EquipmentCardDto(e.getId(), e.getName(), e.getBrand(),
                e.getPrice(), e.getImageUrl());
    }

    public EquipmentDetailDto toDetail(Equipment e) {
        return new EquipmentDetailDto(e.getId(), e.getName(), e.getBrand(), e.getPrice(),
                e.getCategory(), e.getMaterial(), e.getWeightKg(),
                e.getImageUrl(), e.getDescription());
    }
}
