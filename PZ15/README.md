# Практичне заняття 1.5 — покриття сутності тестами та обробка помилок

**Виконав:** Іваненко Ілля, група 231 нг
**Дисципліна:** Розробка застосунків на Spring Boot, модуль 1 (без бази даних)
**Предметна область:** навчальні курси (сутність `Course`: `id`, `title`, `instructor`, `credits`, `description`)

## Запуск

```bash
# тести (потрібна Java 21; під JDK 25 Mockito не працює)
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw test

# застосунок
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw spring-boot:run
```

## Ендпоінти

| Метод | URL | Успіх | Помилки |
|-------|-----|-------|---------|
| GET | `/api/courses` | 200 | — |
| GET | `/api/courses/{id}` | 200 | 404 |
| POST | `/api/courses` | 201 + `Location` | 400 |
| PUT | `/api/courses/{id}` | 200 | 400, 404 |
| DELETE | `/api/courses/{id}` | 204 | 404 |

## Формат помилки (єдиний для всіх)

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "details": ["title: must not be blank", "credits: must be positive"]
}
```

## Структура тестів

```
src/test/java/ua/ivanenko/course/
├── service/CourseServiceImplTest.java   # Mockito, репозиторій і маппер — mock()
└── web/CourseControllerTest.java        # @WebMvcTest + MockMvc + jsonPath, сервіс — @MockBean
```

## Звіт про покриття

### Покрито

| Рівень | Сценарій |
|--------|----------|
| Сервіс | `findAll` повертає список скорочених DTO |
| Сервіс | `findById` існуючого — DTO деталей |
| Сервіс | `findById` неіснуючого — `CourseNotFoundException` |
| Сервіс | `create` — зберігає й повертає DTO з призначеним id |
| Сервіс | `update` існуючого — оновлює й зберігає |
| Сервіс | `update` неіснуючого — виняток, `save` не викликається |
| Сервіс | `delete` існуючого — викликає `deleteById` |
| Сервіс | `delete` неіснуючого — виняток, `deleteById` не викликається |
| Контролер | GET список → 200, `jsonPath` по полю `title` |
| Контролер | GET `/{id}` → 200 з деталями |
| Контролер | GET `/{id}` неіснуючий → 404, тіло: `status`, `error`, `message`, `details` |
| Контролер | POST валідний → 201 + заголовок `Location` |
| Контролер | POST невалідний → 400, `details` — масив із 2 елементів |
| Контролер | POST із битим JSON → 400 |
| Контролер | PUT → 200 і 404 |
| Контролер | DELETE → 204 і 404 |

### Не покрито (і чому)

- **`InMemoryCourseRepository`** — немає окремого тесту: це проста обгортка над `ConcurrentHashMap`, а сервіс за завданням тестується з mock-репозиторієм.
- **`CourseMapper`** — немає окремого тесту: у сервісному тесті він замінений mock-ом, у контролерному не використовується. Логіка тривіальна (копіювання полів).
- **PUT із невалідним тілом (400)** — валідація однакова з POST (той самий DTO та `@Valid`), тож окремий сценарій дублював би перевірку POST.
- **Нечисловий `id` у шляху** (`/api/courses/abc`) — обробник `MethodArgumentTypeMismatchException` є, але тесту на нього немає.
- **Повний інтеграційний тест `@SpringBootTest`** — поза межами завдання (за умовою тільки `@WebMvcTest`).
- **Конкурентний доступ до сховища** — не перевірявся, бо сховище навчальне, в пам'яті.
