package com.ua.armstore.repository;

import com.ua.armstore.AbstractIntegrationTest;
import com.ua.armstore.domain.Equipment;
import com.ua.armstore.repository.jpa.JpaEquipmentRepositoryAdapter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Інтеграційний тест репозиторію на реальному PostgreSQL (ПЗ 2.3).
 * Перевіряє, що через інтерфейс EquipmentRepository Spring підставив саме JPA-адаптер (@Primary),
 * і що JPQL-фільтр, пагінація з сортуванням та id від IDENTITY працюють у справжній БД.
 */
@SpringBootTest
class EquipmentRepositoryIntegrationTest extends AbstractIntegrationTest {

    @Autowired private EquipmentRepository repository;

    @BeforeEach
    void clean() {
        repository.deleteAll();
    }

    private Equipment equipment(String name, String category, String hand, String price) {
        return new Equipment(null, name, "IronGrip", new BigDecimal(price), category,
                "Сталь", 1.0, "/images/x.jpg", "Опис", hand);
    }

    @Test
    void jpaAdapterIsUsed_andDbGeneratesId() {
        assertThat(repository).isInstanceOf(JpaEquipmentRepositoryAdapter.class);

        Equipment saved = repository.save(equipment("Стіл", "Столи", "Обидві", "5000"));

        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findById(saved.getId())).isPresent();
    }

    @Test
    void findByFilters_nullMeansAny_andIgnoresCase() {
        repository.save(equipment("Ремінь П", "Ремені", "Права", "500"));
        repository.save(equipment("Ремінь Л", "Ремені", "Ліва", "500"));
        repository.save(equipment("Стіл", "Столи", "Обидві", "5000"));

        assertThat(repository.findByFilters("ремені", null)).hasSize(2);
        assertThat(repository.findByFilters(null, "ліва")).hasSize(1);
        assertThat(repository.findByFilters("Ремені", "Права"))
                .extracting(Equipment::getName).containsExactly("Ремінь П");
    }

    @Test
    void findPage_appliesPagingAndSorting() {
        for (int i = 1; i <= 7; i++) {
            repository.save(equipment("Товар " + i, "Рукоятки", "Обидві", String.valueOf(i * 100)));
        }

        Page<Equipment> page = repository.findPage(null, null,
                PageRequest.of(0, 3, Sort.by(Sort.Direction.DESC, "price")));

        assertThat(page.getTotalElements()).isEqualTo(7);
        assertThat(page.getTotalPages()).isEqualTo(3);
        assertThat(page.getContent()).extracting(Equipment::getName)
                .containsExactly("Товар 7", "Товар 6", "Товар 5");
    }

    @Test
    void deleteById_returnsFalseForMissing() {
        Equipment saved = repository.save(equipment("Х", "Столи", "Обидві", "100"));

        assertThat(repository.deleteById(saved.getId())).isTrue();
        assertThat(repository.deleteById(saved.getId())).isFalse();
    }
}
