package com.ua.armstore.config;

import com.ua.armstore.domain.Equipment;
import com.ua.armstore.repository.EquipmentRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Початкове наповнення сховища в ПАМ'ЯТІ.
 * ПЗ 2.3: на PostgreSQL стартові дані вставляє міграція Liquibase (002-seed-equipment.yaml),
 * тож сидер працює лише з профілем "inmemory".
 */
@Component
@Profile("inmemory")
public class EquipmentSeeder implements ApplicationRunner {

    private final EquipmentRepository repository;

    public EquipmentSeeder(EquipmentRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(ApplicationArguments args) {
        repository.save(new Equipment(null, "Стіл для армреслінгу Pro Table", "IronGrip",
                new BigDecimal("18500.00"), "Столи", "Сталь, штучна шкіра", 55.0,
                "/images/pro-table.jpg",
                "Професійний змагальний стіл з підлокітниками, рукоятками та регульованими ногами.", "Обидві"));

        repository.save(new Equipment(null, "Рукоятка обертова Rolling Handle", "ArmForce",
                new BigDecimal("1150.00"), "Рукоятки", "Сталь, гума", 1.2,
                "/images/rolling-handle.jpg",
                "Обертова рукоятка для тренування хвату та пронації; кріпиться до блоку або гантелі.", "Обидві"));

        repository.save(new Equipment(null, "Ремінь для тяги Wrist Strap", "IronGrip",
                new BigDecimal("690.00"), "Ремені", "Нейлон", 0.3,
                "/images/wrist-strap.jpg",
                "Ремінь з посиленою петлею для тренування кисті та тяги на блоці.", "Права"));

        repository.save(new Equipment(null, "Фіксатор зап'ястя Wrist Wrap", "PowerArm",
                new BigDecimal("420.00"), "Фіксатори", "Бавовна, еластан", 0.15,
                "/images/wrist-wrap.jpg",
                "Еластичний бинт для стабілізації зап'ястя під час важких тренувань.", "Ліва"));

        repository.save(new Equipment(null, "Еспандер кистьовий Grip Trainer 100 кг", "ArmForce",
                new BigDecimal("380.00"), "Тренажери", "Алюміній, сталева пружина", 0.25,
                "/images/grip-trainer.jpg",
                "Кистьовий еспандер з навантаженням 100 кг для розвитку сили хвату.", "Обидві"));
    }
}
