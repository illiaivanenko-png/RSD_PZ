# Практичне заняття 1.3 — CRUD власної сутності

**Виконав:** Іваненко Ілля, група 231 нг
**Предметна область:** навчальні курси — `Course` (`id`, `title`, `instructor`, `credits`, `level`, `description`)

## Запуск (Java 21)

```powershell
.\mvnw.cmd spring-boot:run
```

## Ендпоінти

| Метод | URL | Успіх | Помилки |
|-------|-----|-------|---------|
| GET | `/api/courses` (фільтр `?level=`) | 200 | — |
| GET | `/api/courses/{id}` | 200 | 404 |
| POST | `/api/courses` | 201 + `Location` | 400 |
| PUT | `/api/courses/{id}` | 200 | 400, 404 |
| DELETE | `/api/courses/{id}` | 204 | 404 |

## Структура

```
ua.ivanenko.course
├── domain/        Course
├── web/           CourseController
│   └── dto/       CourseCardDto, CourseDetailDto, CourseRequest
├── service/       CourseService, CourseServiceImpl
│   └── mapper/    CourseMapper
├── repository/    CourseRepository, InMemoryCourseRepository
├── exception/     CourseNotFoundException (@ResponseStatus 404)
└── seed/          CourseSeeder
```

Приклади curl на всі операції — у [`requests.md`](requests.md).
