# Інструкція — ПЗ 1.1 (магазин ігор, два GET-ендпоінти)

Завдання: `lessons/gz11-first-endpoints/gz11_student_task.md`.

Spring Boot 3.4.13 / Java 21 / Maven, пакет `com.ua.gamestore`, сутність `Game`.

```
src/main/java/com/ua/gamestore/
├── GamestoreApplication.java            — точка входу
├── domain/Game.java                     — доменна модель (без анотацій Spring)
├── repository/
│   ├── GameRepository.java              — інтерфейс сховища
│   └── InMemoryGameRepository.java      — реалізація в пам'яті (ConcurrentHashMap + AtomicLong)
├── config/GameSeeder.java               — 5 стартових ігор (ApplicationRunner)
├── service/
│   ├── GameService.java                 — інтерфейс сервісу
│   ├── GameServiceImpl.java             — findAll, findById
│   └── mapper/GameMapper.java           — Game → GameCardDto / GameDetailDto
├── exception/GameNotFoundException.java — @ResponseStatus(404)
└── web/
    ├── GameController.java              — /api/games
    └── dto/GameCardDto.java, GameDetailDto.java (record)
```

| Метод | URL | Відповідь |
|---|---|---|
| GET | `/api/games` | масив карток `GameCardDto` |
| GET | `/api/games/{id}` | `GameDetailDto` або `404` |

Запуск: `./mvnw spring-boot:run`, перевірка — див. `requests.md`.
