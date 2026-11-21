# Приклади запитів — ПЗ 1.2 (магазин ігор, повний CRUD)

Бек має бути запущений: `cd pz12 && ./mvnw spring-boot:run` (порт 8080).

## 1. Перелік ігор

```bash
curl http://localhost:8080/api/games
```

## 2. Фільтр за платформою (регістр не важливий)

```bash
curl "http://localhost:8080/api/games?platform=PC"
```
Поверне лише ігри для PC (S.T.A.L.K.E.R. 2, Stardew Valley).

## 3. Одна гра з деталями

```bash
curl http://localhost:8080/api/games/1
```

## 4. Створити гру (POST → 201 Created)

```bash
curl -i -X POST http://localhost:8080/api/games \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Hades",
    "developer": "Supergiant Games",
    "price": 499.00,
    "releaseYear": 2020,
    "platform": "Switch",
    "ageRating": 12,
    "coverUrl": "/covers/hades.jpg",
    "description": "Динамічний рогалик про втечу з підземного світу."
  }'
```
Очікувано: `HTTP/1.1 201` і JSON створеної гри з призначеним `id`.

## 5. Оновити гру (PUT → 200 OK)

```bash
curl -i -X PUT http://localhost:8080/api/games/1 \
  -H "Content-Type: application/json" \
  -d '{
    "title": "S.T.A.L.K.E.R. 2: Ultimate Edition",
    "developer": "GSC Game World",
    "price": 1999.00,
    "releaseYear": 2024,
    "platform": "PC",
    "ageRating": 18,
    "coverUrl": "/covers/stalker2.jpg",
    "description": "Розширене видання з доповненнями."
  }'
```
Очікувано: `HTTP/1.1 200` і JSON оновленої гри.

## 6. Оновити неіснуючу гру → 404

```bash
curl -i -X PUT http://localhost:8080/api/games/999 \
  -H "Content-Type: application/json" \
  -d '{ "title": "X", "price": 1, "platform": "PC" }'
```

## 7. Видалити гру (DELETE → 204 No Content)

```bash
curl -i -X DELETE http://localhost:8080/api/games/2
```

## 8. Видалити неіснуючу гру → 404

```bash
curl -i -X DELETE http://localhost:8080/api/games/999
```
