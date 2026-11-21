# ArmStore — інтернет-магазин спорядження для армреслінгу

Самостійна робота до заняття 1.1 (лише backend).

**Стек:** Spring Boot 3.4.x, Java 21, Maven.

## Структура

```
com.ua.armstore
├── ArmstoreApplication          — точка входу
├── domain/Equipment             — доменна модель (без анотацій Spring)
├── repository/
│   ├── EquipmentRepository      — інтерфейс сховища
│   └── InMemoryEquipmentRepository — реалізація в пам'яті
├── service/
│   ├── EquipmentService         — інтерфейс сервісу
│   ├── EquipmentServiceImpl     — реалізація
│   └── mapper/EquipmentMapper   — Equipment → DTO
├── web/
│   ├── EquipmentController      — REST-ендпоінти
│   └── dto/EquipmentCardDto, EquipmentDetailDto
├── config/EquipmentSeeder       — початкові 5 записів
└── exception/EquipmentNotFoundException — 404
```

## Ендпоінти

| Метод | Шлях | Відповідь |
|---|---|---|
| GET | `/api/equipment` | масив карток `EquipmentCardDto` |
| GET | `/api/equipment/{id}` | `EquipmentDetailDto` або 404 |

## Запуск

Відкрити проєкт в IntelliJ IDEA (як Maven-проєкт) і запустити `ArmstoreApplication`,
або з терміналу: `./mvnw spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`). Тести: `./mvnw test`.

Приклади запитів — у [requests.md](requests.md).
