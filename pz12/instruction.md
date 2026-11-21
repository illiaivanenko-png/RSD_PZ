# Інструкція — ПЗ 1.2 (магазин ігор, повний CRUD)

Завдання: `lessons/gz12-crud/gz12_student_task.md`. Проєкт нарощено з `pz11`.

## Що додано порівняно з ПЗ 1.1
- **Поле категорії** — `platform` (PC / PlayStation / Xbox / Switch), заповнене в сидері.
- **Репозиторій:** `findByPlatform(String)` (без урахування регістру), `deleteById(Long)`.
- **Вхідний DTO** `web/dto/GameRequest.java` — record **без `id`**.
- **Маппер:** `toDomain(GameRequest)`.
- **Сервіс:** `findAll(platform)`, `create`, `update`, `delete` (404 для неіснуючого id).
- **Контролер:** `@RequestParam platform`, `@PostMapping` (201), `@PutMapping` (200/404),
  `@DeleteMapping` (204/404).

| Метод | URL | Відповідь |
|---|---|---|
| GET | `/api/games` | усі картки |
| GET | `/api/games?platform=PC` | картки лише цієї платформи |
| GET | `/api/games/{id}` | `GameDetailDto` / `404` |
| POST | `/api/games` | `201` + створена гра |
| PUT | `/api/games/{id}` | `200` + оновлена гра / `404` |
| DELETE | `/api/games/{id}` | `204` / `404` |

Запуск: `./mvnw spring-boot:run`, перевірка — див. `requests.md`.
