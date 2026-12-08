package com.ua.armstore.service;

import com.ua.armstore.domain.Equipment;
import com.ua.armstore.exception.EquipmentNotFoundException;
import com.ua.armstore.repository.EquipmentRepository;
import com.ua.armstore.service.mapper.EquipmentMapper;
import com.ua.armstore.web.dto.EquipmentCardDto;
import com.ua.armstore.web.dto.EquipmentDetailDto;
import com.ua.armstore.web.dto.EquipmentRequest;
import com.ua.armstore.web.dto.PageDto;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * МОДУЛЬНИЙ тест сервісу: Spring не запускається, репозиторій — mock (заглушка),
 * маппер — справжній (він простий і без залежностей).
 */
class EquipmentServiceImplTest {

    private final EquipmentRepository repository = mock(EquipmentRepository.class);
    private final EquipmentMapper mapper = new EquipmentMapper();
    private final EquipmentService service = new EquipmentServiceImpl(repository, mapper);

    private Equipment sampleEquipment() {
        return new Equipment(1L, "Стіл Pro Table", "IronGrip", new BigDecimal("18500.00"),
                "Столи", "Сталь", 55.0, "/images/pro-table.jpg", "Змагальний стіл", "Обидві");
    }

    private EquipmentRequest sampleRequest() {
        return new EquipmentRequest("Ремінь Wrist Strap", "IronGrip", new BigDecimal("690.00"),
                "Ремені", "Нейлон", 0.3, "/images/wrist-strap.jpg", "Ремінь для тяги", "Права");
    }

    @Test
    void findAll_withoutCategory_returnsAllAsCards() {
        when(repository.findAll()).thenReturn(List.of(sampleEquipment()));

        List<EquipmentCardDto> cards = service.findAll(null, null);

        assertThat(cards).hasSize(1);
        assertThat(cards.get(0).name()).isEqualTo("Стіл Pro Table");
        verify(repository, never()).findByFilters(any(), any());
    }

    @Test
    void findAll_withCategory_usesFilter() {
        when(repository.findByFilters("Столи", null)).thenReturn(List.of(sampleEquipment()));

        List<EquipmentCardDto> cards = service.findAll("Столи", null);

        assertThat(cards).hasSize(1);
        verify(repository).findByFilters("Столи", null);
    }

    @Test
    void findAll_withHand_andBlankCategory_passesOnlyHand() {
        when(repository.findByFilters(null, "Права")).thenReturn(List.of(sampleEquipment()));

        List<EquipmentCardDto> cards = service.findAll("  ", "Права");   // порожня категорія → null

        assertThat(cards).hasSize(1);
        verify(repository).findByFilters(null, "Права");
    }

    @Test
    void findById_existing_returnsDetail() {
        when(repository.findById(1L)).thenReturn(Optional.of(sampleEquipment()));

        EquipmentDetailDto dto = service.findById(1L);

        assertThat(dto.id()).isEqualTo(1L);
        assertThat(dto.category()).isEqualTo("Столи");
        assertThat(dto.weightKg()).isEqualTo(55.0);
        assertThat(dto.hand()).isEqualTo("Обидві");
    }

    @Test
    void findById_missing_throwsNotFound() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(999L))
                .isInstanceOf(EquipmentNotFoundException.class);
    }

    @Test
    void create_savesAndReturnsAssignedId() {
        when(repository.save(any(Equipment.class))).thenAnswer(inv -> {
            Equipment e = inv.getArgument(0);
            assertThat(e.getId()).isNull();          // сервіс не задає id сам
            e.setId(6L);                             // «репозиторій» призначає id
            return e;
        });

        EquipmentDetailDto created = service.create(sampleRequest());

        assertThat(created.id()).isEqualTo(6L);
        assertThat(created.name()).isEqualTo("Ремінь Wrist Strap");
    }

    @Test
    void update_existing_keepsSameId() {
        when(repository.findById(1L)).thenReturn(Optional.of(sampleEquipment()));
        when(repository.save(any(Equipment.class))).thenAnswer(inv -> inv.getArgument(0));

        EquipmentDetailDto updated = service.update(1L, sampleRequest());

        assertThat(updated.id()).isEqualTo(1L);
        assertThat(updated.name()).isEqualTo("Ремінь Wrist Strap");
    }

    @Test
    void update_missing_throwsAndDoesNotSave() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(999L, sampleRequest()))
                .isInstanceOf(EquipmentNotFoundException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void delete_existing_callsRepository() {
        when(repository.deleteById(1L)).thenReturn(true);

        service.delete(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void delete_missing_throwsNotFound() {
        when(repository.deleteById(999L)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(999L))
                .isInstanceOf(EquipmentNotFoundException.class);
    }

    // ---------------- ПЗ 2.3 ----------------

    @Test
    void findPage_mapsSpringPageToPageDto() {
        Pageable pageable = PageRequest.of(1, 2);
        // 5 записів усього, на сторінці 1 (друга) — один елемент для простоти
        when(repository.findPage(null, null, pageable))
                .thenReturn(new PageImpl<>(List.of(sampleEquipment()), pageable, 5));

        PageDto<EquipmentCardDto> dto = service.findPage(" ", null, pageable);   // порожня категорія → null

        assertThat(dto.content()).hasSize(1);
        assertThat(dto.content().get(0).name()).isEqualTo("Стіл Pro Table");
        assertThat(dto.page()).isEqualTo(1);
        assertThat(dto.size()).isEqualTo(2);
        assertThat(dto.totalElements()).isEqualTo(5);
        assertThat(dto.totalPages()).isEqualTo(3);
    }

    @Test
    void countByCategory_wrapsRepositoryResult() {
        when(repository.countByCategory("Столи")).thenReturn(3L);

        assertThat(service.countByCategory("Столи").count()).isEqualTo(3L);
    }

    // ---------------- ПЗ 2.5 ----------------

    @Test
    void search_blankQuery_doesNotHitRepository() {
        assertThat(service.search("   ")).isEmpty();
        verify(repository, never()).searchFullText(any());
    }

    @Test
    void search_trimsQueryAndKeepsRepositoryOrder() {
        Equipment second = sampleEquipment();
        second.setId(2L);
        second.setName("Другий");
        when(repository.searchFullText("ремінь")).thenReturn(List.of(second, sampleEquipment()));

        List<EquipmentCardDto> found = service.search("  ремінь ");

        assertThat(found).extracting(EquipmentCardDto::name).containsExactly("Другий", "Стіл Pro Table");
    }
}
