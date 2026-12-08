package com.ua.armstore.web;

import com.ua.armstore.service.EquipmentService;
import com.ua.armstore.web.dto.CategoryCountDto;
import com.ua.armstore.web.dto.EquipmentCardDto;
import com.ua.armstore.web.dto.EquipmentDetailDto;
import com.ua.armstore.web.dto.EquipmentRequest;
import com.ua.armstore.web.dto.PageDto;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/equipment")
public class EquipmentController {

    private final EquipmentService equipmentService;

    public EquipmentController(EquipmentService equipmentService) {
        this.equipmentService = equipmentService;
    }

    /** GET /api/equipment, ?category=Столи, ?hand=Права або обидва фільтри разом */
    @GetMapping
    public List<EquipmentCardDto> list(@RequestParam(required = false) String category,
                                       @RequestParam(required = false) String hand) {
        return equipmentService.findAll(category, hand);
    }

    /**
     * ПЗ 2.3: пагінований і сортований перелік.
     * Spring сам збирає Pageable з ?page=&size=&sort= (page — з 0; sort=price,desc).
     * Типово: 10 на сторінку, сортування за id.
     * Приклад: /api/equipment/page?page=1&size=5&sort=price,desc&category=Рукоятки
     */
    @GetMapping("/page")
    public PageDto<EquipmentCardDto> page(@RequestParam(required = false) String category,
                                          @RequestParam(required = false) String hand,
                                          @PageableDefault(size = 10, sort = "id",
                                                  direction = Sort.Direction.ASC) Pageable pageable) {
        return equipmentService.findPage(category, hand, pageable);
    }

    /**
     * ПЗ 2.5: повнотекстовий пошук за словами з назви/бренду/опису, від найрелевантнішого.
     * Сталий сегмент /search оголошено ПЕРЕД /{id}. Приклад: /api/equipment/search?q=ремінь нейлон
     */
    @GetMapping("/search")
    public List<EquipmentCardDto> search(@RequestParam(defaultValue = "") String q) {
        return equipmentService.search(q);
    }

    /** ПЗ 2.3 (оглядово): читання SQL-view equipment_budget (дешевше за 1000). */
    @GetMapping("/budget")
    public List<EquipmentCardDto> budget() {
        return equipmentService.findBudget();
    }

    /** ПЗ 2.3 (оглядово): виклик збереженої функції count_equipment_by_category. */
    @GetMapping("/count")
    public CategoryCountDto countByCategory(@RequestParam String category) {
        return equipmentService.countByCategory(category);
    }

    @GetMapping("/{id}")
    public EquipmentDetailDto getOne(@PathVariable Long id) {
        return equipmentService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)                       // 201
    public EquipmentDetailDto create(@Valid @RequestBody EquipmentRequest request) {
        return equipmentService.create(request);
    }

    @PutMapping("/{id}")
    public EquipmentDetailDto update(@PathVariable Long id, @Valid @RequestBody EquipmentRequest request) {
        return equipmentService.update(id, request);           // 200 або 404
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        equipmentService.delete(id);
        return ResponseEntity.noContent().build();             // 204
    }
}
