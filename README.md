# ArmStore — інтернет-магазин спорядження для армреслінгу

Власний проєкт курсу «Розробка застосунків на Spring Boot» (лише backend).

- **ПЗ 1.1** — два GET-ендпоінти.
- **ПЗ 1.3** — повний CRUD; нове поле `hand` (для якої руки) і фільтри за категорією та рукою.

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
│   └── dto/EquipmentCardDto, EquipmentDetailDto, EquipmentRequest (вхідний, без id)
├── config/EquipmentSeeder       — початкові 5 записів
└── exception/EquipmentNotFoundException — 404
```

## Ендпоінти

| Метод | Шлях | Відповідь |
|---|---|---|
| GET | `/api/equipment` | масив карток `EquipmentCardDto` (200) |
| GET | `/api/equipment?category=...&hand=...` | фільтр за категорією та/або рукою, без урахування регістру (200) |
| GET | `/api/equipment/{id}` | `EquipmentDetailDto` (200) або 404 |
| POST | `/api/equipment` | тіло `EquipmentRequest` → створений товар (201) |
| PUT | `/api/equipment/{id}` | тіло `EquipmentRequest` → оновлений товар (200) або 404 |
| DELETE | `/api/equipment/{id}` | 204 або 404 |

## Запуск

Відкрити проєкт в IntelliJ IDEA (як Maven-проєкт) і запустити `ArmstoreApplication`,
або з терміналу: `./mvnw spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`). Тести: `./mvnw test`.

Приклади запитів — у [requests.md](requests.md).
