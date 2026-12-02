# Приклади запитів (Практичне заняття 2.3)

**Виконав:** Іваненко Ілля, група 231 нг

Підготовка:

```bash
docker compose up -d
./mvnw spring-boot:run
```

Liquibase сам створює таблицю `courses`, наповнює її 25 стартовими записами, створює view `courses_big`
і функцію `count_courses_by_instructor`.

> ⚠️ Відповіді нижче — **очікувані** значення, розраховані за seed-файлами `002`/`003`. Перед здачею
> запусти застосунок і за потреби заміни блоки відповідей на фактичний вивід (`curl ... | jq`).

## 1. Перша сторінка: `page=0`

```bash
curl -s "http://localhost:8080/api/courses/page?page=0&size=10&sort=id,asc"
```

```json
{
  "content": [
    {
      "id": 1,
      "title": "Основи Java",
      "instructor": "Kovalenko O."
    },
    {
      "id": 2,
      "title": "Spring Boot для початківців",
      "instructor": "Shevchenko I."
    },
    {
      "id": 3,
      "title": "Алгоритми та структури даних",
      "instructor": "Melnyk T."
    },
    {
      "id": 4,
      "title": "Бази даних і SQL",
      "instructor": "Bondar N."
    },
    {
      "id": 5,
      "title": "Вебтехнології",
      "instructor": "Tkachenko V."
    },
    {
      "id": 6,
      "title": "Операційні системи",
      "instructor": "Kovalenko O."
    },
    {
      "id": 7,
      "title": "Комп'ютерні мережі",
      "instructor": "Shevchenko I."
    },
    {
      "id": 8,
      "title": "Тестування програмного забезпечення",
      "instructor": "Melnyk T."
    },
    {
      "id": 9,
      "title": "Docker та контейнеризація",
      "instructor": "Bondar N."
    },
    {
      "id": 10,
      "title": "Git і командна робота",
      "instructor": "Tkachenko V."
    }
  ],
  "page": 0,
  "size": 10,
  "totalElements": 25,
  "totalPages": 3
}
```

## 2. Друга сторінка: `page=1`

```bash
curl -s "http://localhost:8080/api/courses/page?page=1&size=10&sort=id,asc"
```

```json
{
  "content": [
    {
      "id": 11,
      "title": "Об'єктно-орієнтоване програмування",
      "instructor": "Kovalenko O."
    },
    {
      "id": 12,
      "title": "Проєктування архітектури ПЗ",
      "instructor": "Shevchenko I."
    },
    {
      "id": 13,
      "title": "Основи Python",
      "instructor": "Melnyk T."
    },
    {
      "id": 14,
      "title": "Аналіз даних",
      "instructor": "Bondar N."
    },
    {
      "id": 15,
      "title": "Кібербезпека",
      "instructor": "Tkachenko V."
    },
    {
      "id": 16,
      "title": "Мікросервісна архітектура",
      "instructor": "Kovalenko O."
    },
    {
      "id": 17,
      "title": "Функціональне програмування",
      "instructor": "Shevchenko I."
    },
    {
      "id": 18,
      "title": "Основи DevOps",
      "instructor": "Melnyk T."
    },
    {
      "id": 19,
      "title": "Хмарні технології",
      "instructor": "Bondar N."
    },
    {
      "id": 20,
      "title": "Машинне навчання",
      "instructor": "Tkachenko V."
    }
  ],
  "page": 1,
  "size": 10,
  "totalElements": 25,
  "totalPages": 3
}
```

Третя сторінка (`page=2`) містить решту 5 записів (`id` 21–25), `totalPages = 3`.

## 3. Сортування

```bash
# за назвою за спаданням
curl -s "http://localhost:8080/api/courses/page?size=5&sort=title,desc"

# за кількома полями: спочатку credits за спаданням, потім title за зростанням
curl -s "http://localhost:8080/api/courses/page?size=5&sort=credits,desc&sort=title,asc"
```

## 4. Фільтр за викладачем (derived query `findByInstructorContainingIgnoreCase`)

```bash
curl -s "http://localhost:8080/api/courses/page?instructor=kovalenko"
```

```json
{
  "content": [
    {
      "id": 1,
      "title": "Основи Java",
      "instructor": "Kovalenko O."
    },
    {
      "id": 6,
      "title": "Операційні системи",
      "instructor": "Kovalenko O."
    },
    {
      "id": 11,
      "title": "Об'єктно-орієнтоване програмування",
      "instructor": "Kovalenko O."
    },
    {
      "id": 16,
      "title": "Мікросервісна архітектура",
      "instructor": "Kovalenko O."
    },
    {
      "id": 21,
      "title": "Паралельне програмування",
      "instructor": "Kovalenko O."
    }
  ],
  "page": 0,
  "size": 10,
  "totalElements": 5,
  "totalPages": 1
}
```

## 5. Невідоме поле сортування → 400 у єдиному форматі помилки

```bash
curl -s -i "http://localhost:8080/api/courses/page?sort=doesNotExist,asc"
```

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Unknown sort property 'doesNotExist'",
  "details": []
}
```

## 6. SQL-view `courses_big` (курси з `credits >= 5`)

```bash
curl -s "http://localhost:8080/api/courses/big"
```

```json
[
  {
    "id": 1,
    "title": "Основи Java",
    "instructor": "Kovalenko O."
  },
  {
    "id": 2,
    "title": "Spring Boot для початківців",
    "instructor": "Shevchenko I."
  },
  {
    "id": 5,
    "title": "Вебтехнології",
    "instructor": "Tkachenko V."
  },
  {
    "id": 6,
    "title": "Операційні системи",
    "instructor": "Kovalenko O."
  },
  {
    "id": 9,
    "title": "Docker та контейнеризація",
    "instructor": "Bondar N."
  },
  {
    "id": 10,
    "title": "Git і командна робота",
    "instructor": "Tkachenko V."
  },
  {
    "id": 13,
    "title": "Основи Python",
    "instructor": "Melnyk T."
  },
  {
    "id": 14,
    "title": "Аналіз даних",
    "instructor": "Bondar N."
  },
  {
    "id": 17,
    "title": "Функціональне програмування",
    "instructor": "Shevchenko I."
  },
  {
    "id": 18,
    "title": "Основи DevOps",
    "instructor": "Melnyk T."
  },
  {
    "id": 21,
    "title": "Паралельне програмування",
    "instructor": "Kovalenko O."
  },
  {
    "id": 22,
    "title": "UX-дизайн для розробників",
    "instructor": "Shevchenko I."
  },
  {
    "id": 25,
    "title": "Дискретна математика",
    "instructor": "Tkachenko V."
  }
]
```

## 7. Збережена функція `count_courses_by_instructor`

```bash
curl -s -G "http://localhost:8080/api/courses/count-by-instructor" --data-urlencode "instructor=Kovalenko O."
```

```json
{
  "instructor": "Kovalenko O.",
  "count": 5
}
```

## 8. CRUD (як і раніше)

```bash
curl -s -X POST http://localhost:8080/api/courses -H "Content-Type: application/json" \
  -d '{"title":"Нова дисципліна","instructor":"Ivanenko I.","credits":4,"description":"Опис"}'

curl -s http://localhost:8080/api/courses/26
curl -s -X PUT http://localhost:8080/api/courses/26 -H "Content-Type: application/json" \
  -d '{"title":"Оновлена назва","instructor":"Ivanenko I.","credits":5,"description":"Опис"}'
curl -s -i -X DELETE http://localhost:8080/api/courses/26
```

Новий запис отримує `id = 26`, бо після seed лічильник зсунуто через `ALTER TABLE ... RESTART WITH 26`.
