package com.ua.armstore;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;

/**
 * Базовий клас інтеграційних тестів (ПЗ 2.3): справжній PostgreSQL у Docker через Testcontainers.
 *
 * Контейнер — SINGLETON: static-поле стартує один раз на весь прогін і спільне для всіх
 * підкласів (швидше, ніж окремий контейнер на кожен тестовий клас). Після прогону його
 * прибирає Ryuk (службовий контейнер Testcontainers).
 *
 * @DynamicPropertySource підставляє в Spring адресу/логін/пароль саме цього контейнера —
 * замість localhost:5432 з application.yaml. Liquibase накатує міграції на чисту БД.
 */
public abstract class AbstractIntegrationTest {

    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    static {
        POSTGRES.start();
    }

    @DynamicPropertySource
    static void datasourceProps(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }
}
