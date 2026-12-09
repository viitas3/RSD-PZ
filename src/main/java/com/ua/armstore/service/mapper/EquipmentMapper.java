package com.ua.armstore.service.mapper;

import com.ua.armstore.domain.Equipment;
import com.ua.armstore.web.dto.EquipmentCardDto;
import com.ua.armstore.web.dto.EquipmentDetailDto;
import com.ua.armstore.web.dto.EquipmentRequest;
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
                e.getImageUrl(), e.getDescription(), e.getHand());
    }

    /** Вхідний DTO → доменний об'єкт. id тут НЕ встановлюється — це робить сервіс. */
    public Equipment toDomain(EquipmentRequest r) {
        Equipment e = new Equipment();
        e.setName(r.name());
        e.setBrand(r.brand());
        e.setPrice(r.price());
        e.setCategory(r.category());
        e.setMaterial(r.material());
        e.setWeightKg(r.weightKg());
        e.setImageUrl(r.imageUrl());
        e.setDescription(r.description());
        e.setHand(r.hand());
        return e;
    }
}
