package com.ua.armstore.web;

import com.ua.armstore.service.EquipmentService;
import com.ua.armstore.web.dto.EquipmentCardDto;
import com.ua.armstore.web.dto.EquipmentDetailDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/equipment")
public class EquipmentController {

    private final EquipmentService equipmentService;

    public EquipmentController(EquipmentService equipmentService) {
        this.equipmentService = equipmentService;
    }

    @GetMapping
    public List<EquipmentCardDto> list() {
        return equipmentService.findAll();
    }

    @GetMapping("/{id}")
    public EquipmentDetailDto getOne(@PathVariable Long id) {
        return equipmentService.findById(id);
    }
}
