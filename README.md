# ArmStore — інтернет-магазин спорядження для армреслінгу

Власний проєкт курсу «Розробка застосунків на Spring Boot» (лише backend).

- **ПЗ 1.1** — два GET-ендпоінти.
- **ПЗ 1.3** — повний CRUD; нове поле `hand` (для якої руки) і фільтри за категорією та рукою.
- **ПЗ 1.5** — валідація, глобальна обробка помилок, тести трьох рівнів.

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
├── web/GlobalExceptionHandler   — єдиний формат помилок (404, 400)
├── web/dto/ErrorResponse        — status, error, message, details
├── config/EquipmentSeeder       — початкові 5 записів
└── exception/EquipmentNotFoundException — «не знайдено»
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

## Обробка помилок (ПЗ 1.5)

Усі помилки повертаються в єдиному форматі `ErrorResponse`:

```json
{ "status": 404, "error": "Not Found", "message": "Спорядження з id=999 не знайдено", "details": [] }
```

- **404** — неіснуючий id у `GET /{id}`, `PUT /{id}`, `DELETE /{id}`.
- **400** — тіло `POST`/`PUT` не пройшло валідацію (`@Valid`); у `details` — перелік проблем
  (`назва обов'язкова`, `ціна має бути додатною` тощо).

Правила валідації `EquipmentRequest`: `name`, `brand`, `category` — `@NotBlank`;
`price` — `@NotNull` + `@Positive`; `weightKg` — `@PositiveOrZero`.

## Тести і звіт про покриття (ПЗ 1.5)

Запуск (під **Java 21** — Mockito не працює на новіших JDK):

```bash
./mvnw test            # Windows: mvnw.cmd test
```

| Рівень | Клас | Що перевіряє |
|---|---|---|
| Unit (Mockito) | `EquipmentServiceImplTest` | `findAll` з фільтром і без, `findById` (є / 404), `create` (id від репозиторію), `update` (зберігає id / 404 без збереження), `delete` (є / 404). Репозиторій — `mock` |
| Unit | `EquipmentMapperTest` | `toCard`, `toDetail`, `toDomain` (id лишається `null`) |
| Integration — зріз (`@WebMvcTest` + `MockMvc`) | `EquipmentControllerTest` | усі 5 ендпоінтів і фільтр; коди 200/201/204/404/400; тіло помилки через `jsonPath` (`$.status`, `$.message`, `$.details`); невалідні дані не доходять до сервісу. Сервіс — `@MockBean` |
| Integration — наскрізний (`@SpringBootTest`) | `EquipmentApiIntegrationTest` | повний цикл створити → прочитати → оновити → видалити крізь усі шари; фільтр; 404 і 400 з реальною валідацією |

**Автономність наскрізних тестів:** перед кожним тестом `repository.deleteAll()`, кожен тест сам
створює свої дані через `POST` і перевіряє лише їх (не покладається на сидер і на порядок тестів).

### Що не покрито і чому

- **Тіло, що не є JSON, або порожнє тіло** (`HttpMessageNotReadableException`) — окремого обробника
  немає, Spring повертає стандартну 400 не в нашому форматі. Для цього етапу не вимагалось.
- **Нечисловий id у шляху** (`/api/equipment/abc`, `TypeMismatchException`) — так само стандартна
  відповідь Spring, без власного обробника.
- **Конкурентний доступ** до сховища в пам'яті — `ConcurrentHashMap` потокобезпечний, але
  навантажувальних тестів немає: це нефункціональне тестування, поза межами завдання.
- **Репозиторій окремим тестом** — він тривіальний і повністю проходить через наскрізний тест;
  окремі тести репозиторію з'являться в Модулі 2 (реальна БД, Testcontainers).
