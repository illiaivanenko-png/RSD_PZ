# Complact_for_ivanenko — магазин відеоігор (backend)

Самостійні роботи до занять 1.1 та 1.2 (`lessons/gz11-first-endpoints`, `lessons/gz12-crud`).
Предметна область — **магазин відеоігор**, сутність `Game`
(поля: `title`, `developer`, `price`, `releaseYear`, `platform`, `ageRating`, `coverUrl`, `description`).

| Папка | Завдання | Ендпоінти |
|---|---|---|
| `pz11/` | ПЗ 1.1 — два ендпоінти читання | `GET /api/games`, `GET /api/games/{id}` |
| `pz12/` | ПЗ 1.2 — повний CRUD + фільтр | + `?platform=`, `POST`, `PUT /{id}`, `DELETE /{id}` |

Стек: Spring Boot 3.4.13, Java 21, Maven. Запуск: `cd pz11` (або `pz12`) → `./mvnw spring-boot:run`.
