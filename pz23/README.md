# Практичне заняття 2.3 — CRUD власної сутності в PostgreSQL + пагінація і сортування

**Виконав:** Іваненко Ілля, група 231 нг
**Дисципліна:** Розробка застосунків на Spring Boot, модуль 2 (робота з базами даних)
**Предметна область:** навчальні курси (сутність `Course`: `id`, `title`, `instructor`, `credits`, `description`)

Це продовження проєкту з практичного заняття 1.5: сервіс, контролер, DTO та глобальна обробка помилок збережені,
а in-memory сховище замінено на PostgreSQL.

## Запуск

```bash
docker compose up -d                 # PostgreSQL 16 (образ postgres:16-alpine)
./mvnw spring-boot:run               # Liquibase створить схему й 25 стартових записів
./mvnw test                          # потрібен запущений Docker (Testcontainers); Java 21
```

Старий режим з Модуля 1 (без БД): `./mvnw spring-boot:run -Dspring-boot.run.profiles=inmemory`.

## Що змінилося порівняно з 1.5

| Шар | Зміна |
|-----|-------|
| `domain` | `Course` став `@Entity` / `@Table(name="courses")`, ключ `@Id` + `IDENTITY`. Поля та гетери/сетери ті самі |
| `repository` | `CourseRepository` лишився контрактом (+ методи для сторінки, view, функції). Додано `CourseJpaRepository` (Spring Data) та адаптер `JpaCourseRepositoryAdapter` (`@Primary`). `InMemoryCourseRepository` лишився під `@Profile("inmemory")` |
| `service`, `web` | CRUD-код **не змінювався** (DIP). Додано лише нові методи для `/page`, `/big`, `/count-by-instructor` |
| `resources` | `application.yaml` (`ddl-auto: validate`), Liquibase-міграції `001`–`005` |
| `exception` | Додано обробку невідомого поля `sort` та відсутнього параметра → 400 у єдиному форматі |

## Ендпоінти

| Метод | URL | Опис |
|-------|-----|------|
| GET | `/api/courses` | весь перелік (без пагінації, для сумісності) |
| GET | `/api/courses/page?page=&size=&sort=&instructor=` | **пагінований і сортований перелік** (`PageDto`) + фільтр за викладачем |
| GET/POST/PUT/DELETE | `/api/courses`, `/api/courses/{id}` | CRUD |
| GET | `/api/courses/big` | читання з SQL-view `courses_big` |
| GET | `/api/courses/count-by-instructor?instructor=` | виклик збереженої функції |

Формат `PageDto`: `content`, `page`, `size`, `totalElements`, `totalPages`. Значення за замовчуванням: `page=0`, `size=10`, `sort=id`.
Приклади запитів і відповідей — у [requests.md](requests.md).

## Міграції Liquibase

| Файл | Зміст |
|------|-------|
| `001-create-courses.yaml` | `createTable` (id — `BIGINT` identity, PK) |
| `002-seed-courses.yaml` | 20 `insert` + `RESTART WITH 21` |
| `003-seed-more-courses.yaml` | ще 5 записів **окремим changeSet** (редагувати застосований 002 не можна — зміниться checksum) + `RESTART WITH 26` |
| `004-create-view-courses-big.yaml` | `createView courses_big` (курси з `credits >= 5`) |
| `005-create-function-count-by-instructor.yaml` | `CREATE FUNCTION count_courses_by_instructor(varchar)` |

## Тести

```
src/test/java/ua/ivanenko/course/
├── service/CourseServiceImplTest.java        # 1.5: Mockito, CRUD
├── service/CourseServicePageTest.java        # Mockito: пагінація, фільтр, view, функція
├── web/CourseControllerTest.java             # 1.5: @WebMvcTest, CRUD і помилки
├── web/CoursePageControllerTest.java         # @WebMvcTest: параметри запиту -> Pageable
└── integration/                              # реальний PostgreSQL через Testcontainers
    ├── AbstractIntegrationTest.java          # singleton-контейнер, чистить БД перед кожним тестом
    ├── CoursePagingIntegrationTest.java      # 25 записів, size=10 -> 3 сторінки, сортування, фільтр, 400
    ├── CourseCrudIntegrationTest.java        # CRUD проти Postgres
    ├── CourseViewAndFunctionIntegrationTest.java
    └── LiquibaseMigrationIntegrationTest.java
```

Інтеграційні тести автономні: кожен створює власні дані, перед кожним таблиця очищується.

### Що покрито

- Пагінація: перша й остання сторінки, метадані (`totalElements`, `totalPages`), порожня таблиця
- Сортування за зростанням і спаданням, невідоме поле → 400
- Фільтр за викладачем без урахування регістру разом з пагінацією
- Повний CRUD на реальному PostgreSQL, включно з 404 і 400
- Читання з view та виклик функції
- Застосування всіх міграцій на чистій базі (`ddl-auto: validate`)

### Що не покрито (і чому)

- **Стартові дані (seed)** — тести очищують таблицю перед кожним тестом, тому не перевіряють саму кількість записів із міграцій `002`/`003`.
- **Профіль `inmemory`** — не покритий автоматично; перевірявся лише запуском вручну.
- **Пагінація поверх view** (нативний `@Query` + `countQuery`) — не реалізована, це необов'язкова частина завдання.
- **Міграція даних (`UPDATE`-changeSet)** — не робилась, це необов'язкова частина завдання.
- **`Slice<T>`** — не використовується, у завданні потрібен `Page<T>`.

Підготовка до усного опитування — у [docs/oral-questions.md](docs/oral-questions.md).
