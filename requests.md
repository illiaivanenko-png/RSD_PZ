# Приклади запитів (curl) — Course API

Базова адреса: `http://localhost:8080`. Запуск: `.\mvnw.cmd spring-boot:run` (Java 21).

> На Windows у PowerShell `curl` — це псевдонім іншої команди, тому використовуємо **`curl.exe`**.
> На macOS/Linux пишіть просто `curl`, решта без змін.

## Перелік (5 стартових записів додає `CourseSeeder`) → 200

```bash
curl.exe http://localhost:8080/api/courses
```

## Фільтр за рівнем → 200

```bash
curl.exe "http://localhost:8080/api/courses?level=Beginner"
```

## Один курс → 200

```bash
curl.exe http://localhost:8080/api/courses/1
```

## Неіснуючий id → 404

```bash
curl.exe -i http://localhost:8080/api/courses/999
```

## Створити → 201 + заголовок `Location`

```bash
curl.exe -i -X POST http://localhost:8080/api/courses -H "Content-Type: application/json" -d "{\"title\":\"Kotlin\",\"instructor\":\"Melnyk\",\"credits\":4,\"level\":\"Beginner\",\"description\":\"Intro to Kotlin\"}"
```

## Оновити → 200 / 404

```bash
curl.exe -i -X PUT http://localhost:8080/api/courses/1 -H "Content-Type: application/json" -d "{\"title\":\"Java Basics (2nd ed.)\",\"instructor\":\"Petrenko\",\"credits\":5,\"level\":\"Beginner\",\"description\":\"Updated\"}"
```

Неіснуючий id → 404:

```bash
curl.exe -i -X PUT http://localhost:8080/api/courses/999 -H "Content-Type: application/json" -d "{\"title\":\"X\",\"instructor\":\"Y\",\"credits\":1}"
```

## Видалити → 204 / 404

```bash
curl.exe -i -X DELETE http://localhost:8080/api/courses/2
curl.exe -i -X DELETE http://localhost:8080/api/courses/999
```

## Порушення валідації → 400 (самостійна робота, п. 3)

Порожній `title` і від'ємні `credits`:

```bash
curl.exe -i -X POST http://localhost:8080/api/courses -H "Content-Type: application/json" -d "{\"title\":\"\",\"instructor\":\"Melnyk\",\"credits\":-1}"
```
