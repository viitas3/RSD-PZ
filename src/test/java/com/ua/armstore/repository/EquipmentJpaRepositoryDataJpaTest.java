package com.ua.armstore.repository;

import com.ua.armstore.domain.Equipment;
import com.ua.armstore.repository.jpa.EquipmentJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * ПЗ 2.5: тести ЗАПИТІВ на рівні БД — зріз @DataJpaTest (лише JPA: сутності, репозиторії,
 * Liquibase), без контролерів і сервісів.
 *
 * - @DataJpaTest за замовчуванням підмінює БД на вбудовану в пам'яті — нам це не підходить
 *   (FTS, tsvector, тригер — лише PostgreSQL), тому @AutoConfigureTestDatabase(replace = NONE).
 * - Реальний PostgreSQL дає Testcontainers; @ServiceConnection сам підставляє його адресу.
 * - Кожен тест — у транзакції, яка ВІДКОЧУЄТЬСЯ наприкінці, тож тести автономні:
 *   @BeforeEach прибирає seed-дані (теж у межах транзакції), кожен тест готує свої записи.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
class EquipmentJpaRepositoryDataJpaTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> db = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private EquipmentJpaRepository repository;

    @BeforeEach
    void clean() {
        repository.deleteAllInBatch();   // прибрати 20 seed-записів Liquibase (відкотиться після тесту)
    }

    private Equipment save(String name, String brand, String description, String category, String price) {
        // saveAndFlush — щоб INSERT пішов у БД і тригер заповнив search_vector до нативного запиту
        return repository.saveAndFlush(new Equipment(null, name, brand, new BigDecimal(price), category,
                "Сталь", 1.0, "/images/x.jpg", description, "Обидві"));
    }

    @Test
    void search_findsByWord_notSubstring() {
        save("Ремінь для тяги", "IronGrip", "Нейлонова петля", "Ремені", "690");
        save("Стіл Pro", "ArmForce", "Змагальний стіл", "Столи", "18500");

        assertThat(repository.searchFullText("ремінь"))
                .extracting(Equipment::getName).containsExactly("Ремінь для тяги");
        // «ремін» — лише частина слова: FTS шукає цілі слова, тому нічого (на відміну від LIKE '%ремін%')
        assertThat(repository.searchFullText("ремін")).isEmpty();
    }

    @Test
    void search_findsByWordFromDescriptionAndBrand() {
        save("Ремінь для тяги", "IronGrip", "Нейлонова петля", "Ремені", "690");

        assertThat(repository.searchFullText("нейлонова")).hasSize(1);
        assertThat(repository.searchFullText("irongrip")).hasSize(1);   // регістр не важливий
    }

    @Test
    void search_severalWords_narrowResult() {
        save("Ремінь правий", "IronGrip", "Для тяги", "Ремені", "690");
        save("Ремінь лівий", "IronGrip", "Для тяги", "Ремені", "690");

        assertThat(repository.searchFullText("ремінь")).hasSize(2);
        assertThat(repository.searchFullText("ремінь лівий"))   // слова через «І»
                .extracting(Equipment::getName).containsExactly("Ремінь лівий");
    }

    @Test
    void search_ranksMoreRelevantFirst() {
        // слово «магнезія» лише раз в описі
        save("Рукоятка товста", "ArmForce", "Краще тримати з магнезія", "Рукоятки", "540");
        // слово «магнезія» і в назві, і двічі в описі — має бути вище за ts_rank
        save("Магнезія рідка", "PowerArm", "Магнезія для хвату, магнезія без пилу", "Аксесуари", "290");

        List<Equipment> found = repository.searchFullText("магнезія");

        assertThat(found).extracting(Equipment::getName)
                .containsExactly("Магнезія рідка", "Рукоятка товста");
    }

    @Test
    void searchTrigger_updatesVectorOnUpdate() {
        Equipment e = save("Стара назва", "IronGrip", "Опис", "Столи", "100");

        e.setName("Блок настінний");
        repository.saveAndFlush(e);   // UPDATE -> тригер перерахує search_vector

        assertThat(repository.searchFullText("блок")).hasSize(1);
        assertThat(repository.searchFullText("стара")).isEmpty();
    }

    @Test
    void page_returnsRequestedSizeAndTotals() {
        for (int i = 1; i <= 25; i++) {
            save("Товар " + i, "IronGrip", "Опис", "Рукоятки", String.valueOf(100 + i));
        }

        Page<Equipment> page = repository.findPage(null, null,
                PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "price")));

        assertThat(page.getContent()).hasSize(10);
        assertThat(page.getTotalElements()).isEqualTo(25);
        assertThat(page.getTotalPages()).isEqualTo(3);
        assertThat(page.getContent().get(0).getName()).isEqualTo("Товар 25");   // найдорожчий
    }

    @Test
    void filter_byCategoryAndHand_withNullsMeaningAny() {
        save("Ремінь П", "IronGrip", "Опис", "Ремені", "500");
        save("Стіл", "IronGrip", "Опис", "Столи", "500");

        assertThat(repository.findByFilters("ремені", null)).hasSize(1);   // адаптер передає lowercase
        assertThat(repository.findByFilters(null, null)).hasSize(2);
    }
}
