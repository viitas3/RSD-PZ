# Приклади запитів — ArmStore (ПЗ 1.3 CRUD + ПЗ 1.5 обробка помилок)

Застосунок має бути запущений: `./mvnw spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`)
або клас `ArmstoreApplication` в IDE. Порт 8080.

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
Очікувано: `HTTP/1.1 201`, у тілі — створений товар з новим `id` (6).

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
