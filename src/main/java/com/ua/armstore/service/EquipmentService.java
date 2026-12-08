package com.ua.armstore.service;

import com.ua.armstore.web.dto.CategoryCountDto;
import com.ua.armstore.web.dto.EquipmentCardDto;
import com.ua.armstore.web.dto.EquipmentDetailDto;
import com.ua.armstore.web.dto.EquipmentRequest;
import com.ua.armstore.web.dto.PageDto;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface EquipmentService {
    /** Перелік; category і hand — необов'язкові фільтри (null або порожньо = усі). */
    List<EquipmentCardDto> findAll(String category, String hand);

    /** ПЗ 2.3: сторінка карток з метаданими; фільтри ті самі, сортування — з Pageable. */
    PageDto<EquipmentCardDto> findPage(String category, String hand, Pageable pageable);

    /** ПЗ 2.5: повнотекстовий пошук (порожній запит — порожній результат). */
    List<EquipmentCardDto> search(String query);

    /** ПЗ 2.3 (оглядово): бюджетне спорядження з SQL-view. */
    List<EquipmentCardDto> findBudget();

    /** ПЗ 2.3 (оглядово): кількість у категорії через збережену функцію БД. */
    CategoryCountDto countByCategory(String category);

    EquipmentDetailDto findById(Long id);
    EquipmentDetailDto create(EquipmentRequest request);
    EquipmentDetailDto update(Long id, EquipmentRequest request);
    void delete(Long id);
}
