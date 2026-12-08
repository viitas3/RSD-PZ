# ArmStore — інтернет-магазин спорядження для армреслінгу

Власний проєкт курсу «Розробка застосунків на Spring Boot» (лише backend).

- **ПЗ 1.1** — два GET-ендпоінти.
- **ПЗ 1.3** — повний CRUD; нове поле `hand` (для якої руки) і фільтри за категорією та рукою.
- **ПЗ 1.5** — валідація, глобальна обробка помилок, тести трьох рівнів.
- **ПЗ 2.3** — PostgreSQL (Docker) + JPA, схема й дані через Liquibase, пагінація й сортування `/page`, VIEW і збережена функція, тести на Testcontainers.
- **ПЗ 2.5** — повнотекстовий пошук `/search` (tsvector + GIN + тригер, `ts_rank`), тести репозиторію `@DataJpaTest`.
- **ПЗ 2.6** (і самостійна 2.4) — відгуки на спорядження в **MongoDB** (polyglot persistence), вкладені відповіді, тести на Testcontainers.

**Стек:** Spring Boot 3.4.x, Java 21, Maven, PostgreSQL 16 + MongoDB 7 (Docker), Spring Data JPA, Spring Data MongoDB, Liquibase, Testcontainers.

## Структура

```
com.ua.armstore
├── ArmstoreApplication          — точка входу
├── domain/Equipment             — доменна модель, з ПЗ 2.3 — @Entity (таблиця equipment)
├── repository/
│   ├── EquipmentRepository      — інтерфейс сховища (контракт, DIP)
│   ├── InMemoryEquipmentRepository — реалізація в пам'яті, лише @Profile("inmemory")
│   └── jpa/
│       ├── EquipmentJpaRepository     — Spring Data (JpaRepository, @Query, нативні запити)
│       └── JpaEquipmentRepositoryAdapter — адаптер @Primary → PostgreSQL
├── service/
│   ├── EquipmentService         — інтерфейс сервісу
│   ├── EquipmentServiceImpl     — реалізація
│   └── mapper/EquipmentMapper   — Equipment → DTO
├── web/
│   ├── EquipmentController      — REST-ендпоінти
│   └── dto/EquipmentCardDto, EquipmentDetailDto, EquipmentRequest (вхідний, без id), PageDto, CategoryCountDto
├── web/GlobalExceptionHandler   — єдиний формат помилок (404, 400)
├── web/dto/ErrorResponse        — status, error, message, details
├── config/EquipmentSeeder       — 5 записів, лише для профілю inmemory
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
| GET | `/api/equipment/page?page=&size=&sort=` | сторінка карток `PageDto` (+ ті самі фільтри); типово size=10, sort=id |
| GET | `/api/equipment/search?q=...` | повнотекстовий пошук за словами (назва, бренд, опис), від найрелевантнішого |
| GET | `/api/equipment/{id}/reviews` | ПЗ 2.6: відгуки спорядження з MongoDB, найновіші спершу (404, якщо спорядження немає) |
| POST | `/api/equipment/{id}/reviews` | додати відгук → 201; 404 — спорядження немає; 400 — порожній текст / оцінка поза 1–5 |
| POST | `/api/reviews/{reviewId}/replies` | додати вкладену відповідь до відгуку → 201; 404 — відгуку немає |
| GET | `/api/reviews?replyAuthor=...` | відгуки, де відповідав цей автор (запит за вкладеним полем) |
| DELETE | `/api/reviews/{reviewId}` | видалити відгук → 204; 404 — немає |
| GET | `/api/equipment/budget` | бюджетне спорядження з SQL-view `equipment_budget` (ціна < 1000) |
| GET | `/api/equipment/count?category=...` | кількість у категорії — збережена функція `count_equipment_by_category` |

## Запуск (ПЗ 2.3)

Потрібні **Java 21** і запущений **Docker Desktop**.

1. **БД.** Запуск `ArmstoreApplication` з IntelliJ сам піднімає PostgreSQL і MongoDB з `docker-compose.yml`
   (залежність `spring-boot-docker-compose`). Вручну: `docker compose up -d`.
2. **Застосунок:** `./mvnw spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`) або Run в IDE.
   Liquibase на чистій БД сам створює таблицю, 20 стартових записів, VIEW і функцію.
3. **Тести:** `./mvnw test` — Testcontainers сам запускає окремий PostgreSQL у Docker.

In-memory сховище з Модуля 1 лишилось у коді як **друга реалізація того самого інтерфейсу**
(`@Profile("inmemory")`) — демонстрація DIP. Основною є JPA-реалізація (`@Primary`), тож застосунок
працює з PostgreSQL; для тестів Модуля 2 потрібен запущений Docker.

Приклади запитів — у [requests.md](requests.md).

## PostgreSQL, JPA і Liquibase (ПЗ 2.3)

- **DIP.** Інтерфейс `EquipmentRepository` лишився контрактом. Додано `EquipmentJpaRepository`
  (Spring Data) і адаптер `JpaEquipmentRepositoryAdapter` з `@Primary`; in-memory реалізація —
  `@Profile("inmemory")`. Контролер не змінювався в частині CRUD; у сервіс додано лише нові
  методи (пагінація, view, функція) і `@Transactional`.
- **Схема — лише міграції.** `ddl-auto: validate`: Hibernate нічого не створює, а перевіряє, що
  таблиця з Liquibase збігається з `@Entity`.

| Міграція | Що робить |
|---|---|
| `001-create-equipment.yaml` | `createTable equipment` |
| `002-seed-equipment.yaml` | 20 записів `insert` + `ALTER TABLE ... RESTART WITH 21` |
| `003-view-and-function.yaml` | VIEW `equipment_budget` (ціна < 1000) і функція `count_equipment_by_category(text)` |
| `004-fts-search-vector.yaml` | ПЗ 2.5: колонка `search_vector tsvector`, заповнення, GIN-індекс, тригер `BEFORE INSERT OR UPDATE` |

- **Запити.** Похідний метод `findAllByOrderByIdAsc` (SQL з назви методу); JPQL `@Query` з
  опційними фільтрами `(:p IS NULL OR ...)` і `countQuery` для `Page`; нативний SQL для VIEW і функції.
- **Пагінація.** `/page` приймає `Pageable` (`?page=` з 0, `size`, `sort=поле,asc|desc`),
  репозиторій повертає `Page<Equipment>` (рахує `totalElements` окремим count-запитом), сервіс
  мапить його у вузький `PageDto<EquipmentCardDto>`. Сортування за неіснуючим полем → 400.

## Повнотекстовий пошук (ПЗ 2.5)

`GET /api/equipment/search?q=ремінь нейлонова`

- **Що зберігаємо.** Міграція `004` додає колонку `search_vector` (`tsvector`) — нормалізовані слова з
  назви, бренду й опису (`to_tsvector('simple', ...)`). **Тригер** перераховує її при кожному
  `INSERT`/`UPDATE`, **GIN-індекс** («слово → рядки») робить пошук швидким. У `@Entity` колонка не
  мапиться — вона потрібна лише базі.
- **Як шукаємо.** Нативний SQL (у JPQL немає FTS): `search_vector @@ plainto_tsquery('simple', :q)`,
  сортування `ORDER BY ts_rank(...) DESC`. Кілька слів у запиті з'єднуються через «І» і звужують результат.
- **Чим кращий за `LIKE`.** Шукає **слово**, а не підрядок («ремін» не знайде «ремінь», а
  `LIKE '%ремін%'` знайшов би й «стремінь»); не залежить від регістру; ранжує за релевантністю;
  використовує індекс, а `LIKE '%...%'` перебирає всю таблицю.
- **Фільтр** — JPQL `@Query` з опційними параметрами `(:p IS NULL OR ...)` (категорія й рука), а
  похідний метод `findAllByOrderByIdAsc` — для звичайного переліку.

### Тести репозиторію: `@DataJpaTest` (ПЗ 2.5)

`EquipmentJpaRepositoryDataJpaTest` — зріз лише JPA-шару проти **реального PostgreSQL**
(Testcontainers, `@ServiceConnection`), бо `@AutoConfigureTestDatabase(replace = NONE)` вимикає
підміну на вбудовану БД. Кожен тест у транзакції, що **відкочується**; `@BeforeEach` прибирає
seed-дані, кожен тест сам створює свої записи → тести автономні. Перевіряється: пошук за словом
(а не підрядком), за брендом/описом, кілька слів звужують, **порядок за `ts_rank`** (запис, де слово
частіше й у назві, — вище), тригер при оновленні, пагінація (25 записів, `size=10` → 10, 3 сторінки),
фільтри.

### N+1

Проблема N+1 виникає, коли в сутності є **лінивий зв'язок** (`@ManyToOne`/колекція): 1 запит на список
+ N запитів — по одному на зв'язок кожного рядка. Прибирають через `@EntityGraph(attributePaths = ...)`
або `JOIN FETCH`. У `Equipment` зв'язків немає (усі поля — прості колонки однієї таблиці), тому
перелік і так виконується **одним** `SELECT` — N+1 тут не виникає.

## Відгуки в MongoDB — polyglot persistence (ПЗ 2.6)

Основний каталог (`Equipment`) лишається в **PostgreSQL**, а **відгуки** — у **MongoDB**
(колекція `equipment_reviews`, клас `Review` з `@Document`, `@Id` → `_id`).

**Чому саме відгуки — у Mongo, а не в Postgres:**
- **Гнучка структура.** Відгук — це «записка» з різним набором полів: в одного є `usedFor`
  («тренування», «змагання»), в іншого немає; згодом можуть з'явитися фото, плюси/мінуси тощо.
  Документу не потрібна наперед оголошена схема й міграції на кожне нове поле.
- **Вкладені дані без JOIN.** Відповіді (`replies`) зберігаються **всередині** документа відгуку:
  відгук разом з усією гілкою відповідей читається й пишеться одним документом, без окремої таблиці.
- **Не потрібні транзакції й зв'язки з каталогом.** Відгуки лише читають і додають; ціни, наявність,
  пошук і звіти — у Postgres, де важливі схема, обмеження й транзакції.

**Узгодженість двох сховищ.** Між Postgres і Mongo **немає зовнішнього ключа**: `equipmentId` у
відгуку — звичайне поле. Тому узгодженість забезпечує **код**: `ReviewServiceImpl` перед
додаванням/читанням відгуків перевіряє, що спорядження існує в Postgres, інакше — 404.
(Обмеження: при видаленні спорядження його відгуки в Mongo лишаються — їх недоступно через API,
бо `GET .../reviews` повертає 404; прибирання «сиріт» — окрема задача.)

**Репозиторій.** `ReviewRepository extends MongoRepository<Review, String>` — готовий CRUD плюс
похідні методи: `findByEquipmentIdOrderByCreatedAtDesc`, `countByEquipmentId` і запит **за
вкладеним полем** `findByRepliesAuthorOrderByCreatedAtDesc` (`replies.author`).

**Тести.** `ReviewApiIntegrationTest` — реальні Postgres + Mongo (Testcontainers, singleton у
`AbstractIntegrationTest`), перед кожним тестом чистяться **обидва** сховища. Методи тестів
виконуються у **випадковому порядку** (`junit-platform.properties`, `MethodOrderer$Random`) —
перевірка автономності. `ReviewServiceImplTest` — модульний (Mockito).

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

Запуск (під **Java 21** — Mockito не працює на новіших JDK; для ПЗ 2.3 потрібен запущений Docker):

```bash
./mvnw test            # Windows: mvnw.cmd test
```

| Рівень | Клас | Що перевіряє |
|---|---|---|
| Unit (Mockito) | `EquipmentServiceImplTest` | `findAll` з фільтром і без, `findById` (є / 404), `create` (id від репозиторію), `update` (зберігає id / 404 без збереження), `delete` (є / 404). Репозиторій — `mock` |
| Unit | `EquipmentMapperTest` | `toCard`, `toDetail`, `toDomain` (id лишається `null`) |
| Integration — зріз (`@WebMvcTest` + `MockMvc`) | `EquipmentControllerTest` | усі 5 ендпоінтів і фільтр; коди 200/201/204/404/400; тіло помилки через `jsonPath` (`$.status`, `$.message`, `$.details`); невалідні дані не доходять до сервісу. Сервіс — `@MockBean` |
| Integration — наскрізний (`@SpringBootTest` + Testcontainers) | `EquipmentApiIntegrationTest` | повний цикл CRUD крізь усі шари до PostgreSQL; фільтри; 404 і 400; **пагінація** (25 записів, `size=10` → 10 у вмісті, `totalElements=25`, 3 сторінки); сортування `price,desc`; невідоме поле сортування → 400; VIEW і функція |
| Integration — репозиторій (Testcontainers) | `EquipmentRepositoryIntegrationTest` | підставлено саме JPA-адаптер (`@Primary`); id генерує БД; JPQL-фільтри з `null`; `Page` із сортуванням |
| Integration — міграції | `LiquibaseMigrationIntegrationTest` | на чистій БД застосовано всі changeSet'и; таблиця, VIEW і функція існують |
| Integration — MongoDB (Testcontainers) | `ReviewApiIntegrationTest` | ПЗ 2.6: відгук → перелік (найновіші спершу); 404 для неіснуючого спорядження (і нічого не збережено); 400; вкладена відповідь і пошук за `replies.author`; видалення |
| Unit (Mockito) | `ReviewServiceImplTest` | перевірка існування спорядження перед записом у Mongo; вкладені відповіді; 404 при видаленні |
| Зріз JPA (`@DataJpaTest` + Testcontainers) | `EquipmentJpaRepositoryDataJpaTest` | ПЗ 2.5: FTS за словом / не підрядком, кілька слів, релевантність `ts_rank`, тригер, пагінація, фільтри |

**Автономність:** усі тести з БД успадковують `AbstractIntegrationTest` (один спільний контейнер
PostgreSQL на прогін, `@DynamicPropertySource`). Перед кожним тестом `repository.deleteAll()`
(прибирає й seed-дані Liquibase), кожен тест сам створює свої дані й перевіряє лише їх.

### Що не покрито і чому

- **Тіло, що не є JSON, або порожнє тіло** (`HttpMessageNotReadableException`) — окремого обробника
  немає, Spring повертає стандартну 400 не в нашому форматі. Для цього етапу не вимагалось.
- **Нечисловий id у шляху** (`/api/equipment/abc`, `TypeMismatchException`) — так само стандартна
  відповідь Spring, без власного обробника.
- **Конкурентний доступ** до сховища в пам'яті — `ConcurrentHashMap` потокобезпечний, але
  навантажувальних тестів немає: це нефункціональне тестування, поза межами завдання.
- **Сортування в профілі `inmemory`** — спрощене (лише за id); основний режим — PostgreSQL.
