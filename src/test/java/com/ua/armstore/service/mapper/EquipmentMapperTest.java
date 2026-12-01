package com.ua.armstore.service.mapper;

import com.ua.armstore.domain.Equipment;
import com.ua.armstore.web.dto.EquipmentCardDto;
import com.ua.armstore.web.dto.EquipmentDetailDto;
import com.ua.armstore.web.dto.EquipmentRequest;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/** МОДУЛЬНИЙ тест маппера: чистий JUnit, без Spring. */
class EquipmentMapperTest {

    private final EquipmentMapper mapper = new EquipmentMapper();

    private final Equipment equipment = new Equipment(1L, "Стіл Pro Table", "IronGrip",
            new BigDecimal("18500.00"), "Столи", "Сталь", 55.0, "/images/pro-table.jpg", "Опис", "Обидві");

    @Test
    void toCard_takesOnlyCardFields() {
        EquipmentCardDto card = mapper.toCard(equipment);

        assertThat(card.id()).isEqualTo(1L);
        assertThat(card.brand()).isEqualTo("IronGrip");
        assertThat(card.imageUrl()).isEqualTo("/images/pro-table.jpg");
    }

    @Test
    void toDetail_copiesAllFields() {
        EquipmentDetailDto d = mapper.toDetail(equipment);

        assertThat(d.category()).isEqualTo("Столи");
        assertThat(d.material()).isEqualTo("Сталь");
        assertThat(d.weightKg()).isEqualTo(55.0);
        assertThat(d.description()).isEqualTo("Опис");
        assertThat(d.hand()).isEqualTo("Обидві");
    }

    @Test
    void toDomain_mapsRequestAndLeavesIdNull() {
        EquipmentRequest r = new EquipmentRequest("Ремінь", "PowerArm", new BigDecimal("690.00"),
                "Ремені", "Нейлон", 0.3, "/images/s.jpg", "Опис", "Права");

        Equipment e = mapper.toDomain(r);

        assertThat(e.getId()).isNull();
        assertThat(e.getName()).isEqualTo("Ремінь");
        assertThat(e.getPrice()).isEqualByComparingTo("690.00");
        assertThat(e.getCategory()).isEqualTo("Ремені");
        assertThat(e.getHand()).isEqualTo("Права");
    }
}
