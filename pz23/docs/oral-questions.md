# Підготовка до усного опитування (5 питань × 2 бали)

Короткі відповіді, прив'язані до цього проєкту.

## 1. Як in-memory репозиторій замінено на JpaRepository без зміни сервісу/контролера (DIP)?

`CourseServiceImpl` залежить від інтерфейсу `CourseRepository`, а не від конкретної реалізації. Я додав
`CourseJpaRepository extends JpaRepository<Course, Long>` та адаптер `JpaCourseRepositoryAdapter implements CourseRepository`
з `@Primary`: він делегує виклики у Spring Data. Стару `InMemoryCourseRepository` не видаляв, а позначив
`@Profile("inmemory")`. Сервіс і контролер про JPA не знають; змінилась лише реалізація.

## 2. Що таке Pageable, Page<T> і чим Page відрізняється від Slice?

`Pageable` — запит сторінки: номер, розмір, сортування. `Page<T>` — відповідь: вміст сторінки плюс метадані
(`totalElements`, `totalPages`); щоб їх дізнатись, Spring Data робить додатковий `count`-запит. `Slice<T>` не рахує
загальну кількість, а знає лише, чи є наступний зріз, тому легший на великих наборах. Назовні віддаю власний
`PageDto`, а не Spring-тип `Page`, щоб контракт API не залежав від внутрішніх типів.

## 3. Як ?page=&size=&sort= перетворюються на Pageable?

Контролер приймає `Pageable` параметром методу. Spring Data web-підтримка
(`PageableHandlerMethodArgumentResolver`) збирає його із параметрів запиту: `page` (з 0, типово 0), `size` (типово 20,
у мене через `@PageableDefault` — 10), `sort=поле,asc|desc` (можна кілька `sort`). Це перевіряє тест
`CoursePageControllerTest.page_requestParamsAreConvertedToPageable`.

## 4. Як працюють derived queries та @Query (JPQL)?

Derived query: Spring Data розбирає назву методу. `findByInstructorContainingIgnoreCase` перетворюється на
`WHERE upper(instructor) LIKE upper('%?%')`; додатковий параметр `Pageable` додає пагінацію й сортування.
`@Query` з JPQL задає запит явно, наприклад з опційним параметром `(:p IS NULL OR ...)`; для нативного SQL
додається `nativeQuery = true`. У проєкті derived query — фільтр, а `@Query(nativeQuery = true)` — view і функція.

## 5. Навіщо SQL-view і збережена функція та як викликати їх із JPA?

View — збережений іменований запит, який читається як таблиця. Мій `courses_big` віддає курси з `credits >= 5`,
створений Liquibase-міграцією `004`. З JPA читаю нативним `@Query("SELECT * FROM courses_big ...")`.
Функція — іменований код у БД, що повертає значення: `count_courses_by_instructor(varchar)` (міграція `005`);
викликаю нативним `@Query("SELECT count_courses_by_instructor(:instructor)")`.

## Додатково, якщо спитають

- **Чому `ddl-auto: validate`?** Схему створює тільки Liquibase, Hibernate лише перевіряє, що вона збігається з сутністю.
- **Чому seed 003 окремим файлом?** Liquibase зберігає checksum застосованих changeSet; редагування `002` зламало б старт.
- **Навіщо `RESTART WITH`?** Seed вставляє `id` явно, тож лічильник identity треба зсунути, інакше новий запис отримає `id=1` і впаде на PK.
- **Навіщо Testcontainers?** Тести йдуть проти реального PostgreSQL (з view і функцією), а не проти H2 з іншим діалектом.
