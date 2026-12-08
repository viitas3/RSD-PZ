package com.ua.armstore;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Перевіряє, що на ЧИСТІЙ БД (контейнер Testcontainers) Liquibase сам створив усе потрібне:
 * застосовані changeSet'и записані в DATABASECHANGELOG, таблиця, VIEW і функція існують.
 * Сам факт, що контекст піднявся з ddl-auto=validate, означає: схема збігається з @Entity.
 */
@SpringBootTest
class LiquibaseMigrationIntegrationTest extends AbstractIntegrationTest {

    @Autowired private JdbcTemplate jdbc;

    @Test
    void allChangeSetsAreApplied() {
        List<String> ids = jdbc.queryForList(
                "SELECT id FROM databasechangelog ORDER BY orderexecuted", String.class);

        assertThat(ids).containsExactly(
                "001-create-equipment",
                "002-seed-equipment",
                "003-create-budget-view",
                "003-create-count-function",
                "004-fts-search-vector");
    }

    @Test
    void tableViewAndFunctionExist() {
        Integer tables = jdbc.queryForObject(
                "SELECT count(*) FROM information_schema.tables WHERE table_name = 'equipment'",
                Integer.class);
        Integer views = jdbc.queryForObject(
                "SELECT count(*) FROM information_schema.views WHERE table_name = 'equipment_budget'",
                Integer.class);
        Integer functions = jdbc.queryForObject(
                "SELECT count(*) FROM pg_proc WHERE proname = 'count_equipment_by_category'",
                Integer.class);

        assertThat(tables).isEqualTo(1);
        assertThat(views).isEqualTo(1);
        assertThat(functions).isEqualTo(1);
    }
}
