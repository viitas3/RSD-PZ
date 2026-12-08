# Приклади запитів — ArmStore (ПЗ 1.3 CRUD, ПЗ 1.5 помилки, ПЗ 2.3–2.5 PostgreSQL, пагінація, пошук, ПЗ 2.6 MongoDB)

Застосунок має бути запущений: `./mvnw spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`)
або клас `ArmstoreApplication` в IDE. Порт 8080. Потрібен запущений Docker (PostgreSQL).
У базі після міграцій — 20 стартових записів (id 1–20).

> У Windows PowerShell пишіть `curl.exe`, а JSON у `-d` беріть у подвійні лапки з екрануванням
> або запускайте з Git Bash. Нижче — синтаксис bash.

---

## 1. Перелік спорядження (GET → 200)

```bash
curl http://localhost:8080/api/equipment
```

## 2. Фільтри (GET ?category= / ?hand= → 200)

Поле `hand` — для якої руки спорядження: `Права`, `Ліва` або `Обидві`.

```bash
# за категорією
curl "http://localhost:8080/api/equipment?category=Рукоятки"

# за рукою
curl "http://localhost:8080/api/equipment?hand=Права"

# обидва фільтри разом
curl "http://localhost:8080/api/equipment?category=Ремені&hand=Права"
```

## 3. Один товар з деталями (GET /{id} → 200)

```bash
curl http://localhost:8080/api/equipment/1
```

## 4. Неіснуючий товар → 404 зі структурованим тілом

```bash
curl -i http://localhost:8080/api/equipment/999
```
Очікувано:
```json
{ "status": 404, "error": "Not Found", "message": "Спорядження з id=999 не знайдено", "details": [] }
```

## 5. Створити (POST → 201 Created)

```bash
curl -i -X POST http://localhost:8080/api/equipment \
  -H "Content-Type: application/json" \
  -d '{ "name": "Рукоятка товста Fat Grip", "brand": "ArmForce", "price": 540.00,
        "category": "Рукоятки", "material": "Гума", "weightKg": 0.4,
        "imageUrl": "/images/fat-grip.jpg", "description": "Насадка на гриф для розвитку хвату.",
        "hand": "Обидві" }'
```
Очікувано: `HTTP/1.1 201`, у тілі — створений товар з новим `id` (21 — після 20 стартових).

## 6. Оновити (PUT /{id} → 200)

```bash
curl -i -X PUT http://localhost:8080/api/equipment/2 \
  -H "Content-Type: application/json" \
  -d '{ "name": "Рукоятка обертова Rolling Handle v2", "brand": "ArmForce", "price": 1250.00,
        "category": "Рукоятки", "material": "Сталь, гума", "weightKg": 1.2,
        "imageUrl": "/images/rolling-handle.jpg", "description": "Оновлена версія рукоятки.",
        "hand": "Права" }'
```

## 7. Оновити неіснуючий → 404

```bash
curl -i -X PUT http://localhost:8080/api/equipment/999 \
  -H "Content-Type: application/json" \
  -d '{ "name": "X", "brand": "Y", "price": 1, "category": "Z" }'
```

## 8. Видалити (DELETE /{id} → 204 No Content)

```bash
curl -i -X DELETE http://localhost:8080/api/equipment/3
```

## 9. Видалити неіснуючий → 404

```bash
curl -i -X DELETE http://localhost:8080/api/equipment/999
```

## 10. Невалідне тіло → 400 з переліком проблем (ПЗ 1.5)

```bash
curl -i -X POST http://localhost:8080/api/equipment \
  -H "Content-Type: application/json" \
  -d '{ "name": "", "brand": "", "price": -5, "category": "", "weightKg": -1 }'
```
Очікувано (порядок рядків у `details` може відрізнятися):
```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Помилка валідації вхідних даних",
  "details": [
    "name: назва обов'язкова",
    "brand: бренд обов'язковий",
    "price: ціна має бути додатною",
    "category: категорія обов'язкова",
    "weightKg: вага не може бути від'ємною"
  ]
}
```

---

# ПЗ 2.3 — пагінація, сортування, VIEW і функція

## 11. Перша сторінка (page=0) → 200

```bash
curl "http://localhost:8080/api/equipment/page?page=0&size=5"
```
Очікувано (скорочено): 5 карток (id 1–5) і метадані:
```json
{
  "content": [ { "id": 1, "name": "Стіл для армреслінгу Pro Table", ... }, ... ],
  "page": 0,
  "size": 5,
  "totalElements": 20,
  "totalPages": 4
}
```

## 12. Друга сторінка (page=1) → 200

```bash
curl "http://localhost:8080/api/equipment/page?page=1&size=5"
```
Очікувано: наступні 5 карток (id 6–10), `"page": 1`, `"totalElements": 20`, `"totalPages": 4`.

## 13. Сортування за ціною (найдорожчі спочатку)

```bash
curl "http://localhost:8080/api/equipment/page?size=3&sort=price,desc"
```
Очікувано: `Стіл для армреслінгу Pro Table` (18500), `Стіл тренувальний Home Table` (9800),
`Блок настінний Cable Station` (7200).

Кілька полів: `?sort=category,asc&sort=price,desc`.

## 14. Пагінація з фільтром

```bash
curl "http://localhost:8080/api/equipment/page?category=Рукоятки&size=2&sort=price,asc"
```
Очікувано: 2 найдешевші рукоятки, `"totalElements": 5`, `"totalPages": 3`.

## 15. Сортування за неіснуючим полем → 400

```bash
curl -i "http://localhost:8080/api/equipment/page?sort=abc"
```

## 16. SQL-view: бюджетне спорядження (ціна < 1000)

```bash
curl http://localhost:8080/api/equipment/budget
```
Очікувано: 12 карток від найдешевшої (`Магнезія Liquid Chalk`, 290) до `Рукоятка «Кобра» Cobra Handle` (980).

## 17. Збережена функція: кількість у категорії

```bash
curl "http://localhost:8080/api/equipment/count?category=Рукоятки"
```
Очікувано:
```json
{ "category": "Рукоятки", "count": 5 }
```

---

# ПЗ 2.5 — повнотекстовий пошук

## 18. Пошук за словом → 200

```bash
curl "http://localhost:8080/api/equipment/search?q=ремінь"
```
Очікувано: 4 ремені (`Wrist Strap`, `Wrist Strap L`, `Safety Belt`, `Ремінь-петля ... Cable Loop`),
від найрелевантнішого (вище ті, де «ремінь» і в назві, і в описі).

## 19. Пошук із кількох слів (звужує результат)

```bash
curl "http://localhost:8080/api/equipment/search?q=ремінь%20петлею"
```
Очікувано: лише ремені, в описі яких є слово «петлею» (`Wrist Strap`, `Wrist Strap L`).

## 20. Частина слова НЕ знаходить (пошук за словами, а не підрядком)

```bash
curl "http://localhost:8080/api/equipment/search?q=ремін"
```
Очікувано: `[]`.

## 21. Пошук за брендом

```bash
curl "http://localhost:8080/api/equipment/search?q=irongrip"
```

> Дві сторінки переліку (`page=0`, `page=1`) — приклади 11–12; фільтр — приклади 2 і 14.

---

# ПЗ 2.6 — відгуки в MongoDB

## 22. Додати відгук → 201

```bash
curl -i -X POST http://localhost:8080/api/equipment/1/reviews \
  -H "Content-Type: application/json" \
  -d '{ "author": "Іван", "rating": 5, "text": "Стіл не хитається навіть на важких поєдинках", "usedFor": "змагання" }'
```
Очікувано: `HTTP/1.1 201`, у тілі `id` — рядок (ObjectId MongoDB), `replies: []`.

## 23. Перелік відгуків (найновіші спершу) → 200

```bash
curl http://localhost:8080/api/equipment/1/reviews
```

## 24. Відгук до неіснуючого спорядження → 404

```bash
curl -i -X POST http://localhost:8080/api/equipment/999/reviews \
  -H "Content-Type: application/json" \
  -d '{ "author": "Іван", "rating": 5, "text": "Текст" }'
```

## 25. Порожній текст / оцінка поза 1–5 → 400

```bash
curl -i -X POST http://localhost:8080/api/equipment/1/reviews \
  -H "Content-Type: application/json" \
  -d '{ "author": "Іван", "rating": 6, "text": "" }'
```
Очікувано: `400`, у `details` — `rating: оцінка від 1 до 5` і `text: текст відгуку обов'язковий`.

## 26. Відповідь на відгук (вкладений документ) → 201

```bash
curl -i -X POST http://localhost:8080/api/reviews/<id-відгуку>/replies \
  -H "Content-Type: application/json" \
  -d '{ "author": "Магазин", "text": "Дякуємо за відгук!" }'
```

## 27. Пошук за вкладеним полем: де відповідав «Магазин»

```bash
curl "http://localhost:8080/api/reviews?replyAuthor=Магазин"
```

## 28. Видалити відгук → 204 (повторно → 404)

```bash
curl -i -X DELETE http://localhost:8080/api/reviews/<id-відгуку>
```
