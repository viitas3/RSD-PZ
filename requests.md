# Приклади запитів — ArmStore (Заняття 1.1)

Застосунок має бути запущений: `./mvnw spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`) або клас `ArmstoreApplication` в IDE. Порт 8080.

На цьому етапі є лише **два GET-ендпоінти** (перегляд). Дані задаються в `EquipmentSeeder`.

---

## 1. Перелік спорядження (картки)

```bash
curl http://localhost:8080/api/equipment
```

Очікувана відповідь (скорочено):
```json
[
  { "id": 1, "name": "Стіл для армреслінгу Pro Table", "brand": "IronGrip", "price": 18500.00, "imageUrl": "/images/pro-table.jpg" },
  { "id": 2, "name": "Рукоятка обертова Rolling Handle", "brand": "ArmForce", "price": 1150.00, "imageUrl": "/images/rolling-handle.jpg" }
]
```

---

## 2. Один товар з деталями

```bash
curl http://localhost:8080/api/equipment/1
```

Очікувана відповідь:
```json
{
  "id": 1,
  "name": "Стіл для армреслінгу Pro Table",
  "brand": "IronGrip",
  "price": 18500.00,
  "category": "Столи",
  "material": "Сталь, штучна шкіра",
  "weightKg": 55.0,
  "imageUrl": "/images/pro-table.jpg",
  "description": "Професійний змагальний стіл з підлокітниками, рукоятками та регульованими ногами."
}
```

---

## 3. Неіснуючий товар → 404

```bash
curl -i http://localhost:8080/api/equipment/999
```

Очікувано: перший рядок `HTTP/1.1 404`.

> У Windows PowerShell замість `curl` можна використати `curl.exe` або
> `Invoke-RestMethod http://localhost:8080/api/equipment`.
