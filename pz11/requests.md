# Приклади запитів — ПЗ 1.1 (магазин ігор)

Бек має бути запущений: `cd pz11 && ./mvnw spring-boot:run` (порт 8080).

## 1. Перелік ігор (картки)

```bash
curl http://localhost:8080/api/games
```

Очікувана відповідь (скорочено):
```json
[
  { "id": 1, "title": "S.T.A.L.K.E.R. 2: Heart of Chornobyl", "platform": "PC", "price": 1499.00, "coverUrl": "/covers/stalker2.jpg" },
  { "id": 2, "title": "The Legend of Zelda: Tears of the Kingdom", "platform": "Switch", "price": 2199.00, "coverUrl": "/covers/zelda-totk.jpg" }
]
```

## 2. Одна гра з деталями

```bash
curl http://localhost:8080/api/games/1
```

```json
{
  "id": 1,
  "title": "S.T.A.L.K.E.R. 2: Heart of Chornobyl",
  "developer": "GSC Game World",
  "price": 1499.00,
  "releaseYear": 2024,
  "platform": "PC",
  "ageRating": 18,
  "coverUrl": "/covers/stalker2.jpg",
  "description": "Шутер з елементами виживання у відкритому світі Зони відчуження."
}
```

## 3. Неіснуюча гра → 404

```bash
curl -i http://localhost:8080/api/games/999
```
Очікувано: `HTTP/1.1 404`.
