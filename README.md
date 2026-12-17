https://nkalacev90-cloud.github.io/-3-/ для просмотра Kanbana

Help Desk API
Backend для системы заявок (help desk) на Javalin. Хранит заявки, комментарии и историю изменений в одном JSON-файле (или в памяти для тестов). Отдаёт REST API и статический фронтенд.

Стек
Java, Javalin

Jackson (jackson-datatype-jsr310 для Instant)

Хранилище: data/helpdesk.json (env DATA_FILE) или in-memory

Статика: src/main/resources/public

Запуск
Переменные окружения
Переменная	По умолчанию	Описание
PORT	7070	Порт HTTP-сервера
DATA_FILE	data/helpdesk.json	Путь к JSON-файлу с данными
Запуск
bash
./gradlew run
# или
java -cp ... ru.ithub.helpdesk.Main
Точная команда зависит от системы сборки (Gradle/Maven) — уточнить по build.gradle / pom.xml.

После старта:

API: http://localhost:7070/api/...

Фронтенд: http://localhost:7070/

Health-check: GET http://localhost:7070/api/health → {"status":"ok"}

Конфигурация приложения
ru.ithub.helpdesk.config.AppConfig:

createApp() — приложение с in-memory репозиториями (для тестов; каждый вызов даёт чистое хранилище).

createApp(Path dataFile) — приложение с хранением в JSON-файле.

CORS: разрешён любой хост (anyHost()).

Статика: /public из classpath, открывается на /.

JSON: Jackson; даты — ISO-8601 (WRITE_DATES_AS_TIMESTAMPS отключён); неизвестные поля игнорируются (FAIL_ON_UNKNOWN_PROPERTIES отключён).

Структура пакетов
text
ru.ithub.helpdesk
├── Main.java                 — точка входа, читает PORT и DATA_FILE
├── config
│   ├── AppConfig.java        — сборка Javalin, CORS, статика, регистрация контроллеров
│   └── JsonMapperFactory.java— настройка ObjectMapper
├── controller
│   ├── TicketController.java — /api/tickets
│   ├── CommentController.java— /api/tickets/{id}/comments
│   ├── ErrorHandler.java     — маппинг исключений в HTTP-коды
│   └── Params.java           — парсинг id и enum из query
├── dto
│   ├── CreateTicketRequest.java
│   ├── ChangeStatusRequest.java
│   ├── AssignRequest.java
│   ├── TicketFilter.java
│   ├── CreateCommentRequest.java
│   └── ErrorResponse.java
├── exception
│   ├── ValidationException.java
│   ├── NotFoundException.java
│   └── InvalidStatusTransitionException.java
├── model
│   ├── Ticket.java
│   ├── Status.java
│   ├── Category.java
│   ├── Priority.java
│   ├── HistoryEntry.java
│   └── Comment.java
├── repository
│   ├── TicketRepository.java
│   ├── CommentRepository.java
│   ├── HistoryRepository.java
│   ├── file/                 — реализации поверх JSON-файла
│   └── memory/               — in-memory реализации
└── service
    ├── TicketService.java
    ├── CommentService.java
    ├── HistoryService.java
    └── Validators.java
Модели
Ticket
json
{
  "id": 1,
  "title": "Собрать функциональные и нефункциональные требования",
  "description": "Описание задачи",
  "category": "SOFTWARE",
  "priority": "HIGH",
  "audience": "420",
  "status": "NEW",
  "author": "MG",
  "assignee": null,
  "createdAt": "2026-01-15T10:20:30.123Z",
  "updatedAt": "2026-01-15T10:20:30.123Z",
  "allowedStatuses": ["IN_PROGRESS", "CLOSED"]
}
allowedStatuses — вычисляемое поле (только чтение): статусы, в которые заявку можно перевести сейчас.

assignee может быть null.

description, audience могут быть пустыми строками.

HistoryEntry
json
{
  "id": 10,
  "ticketId": 1,
  "field": "status",
  "oldValue": null,
  "newValue": "NEW",
  "changedBy": "MG",
  "changedAt": "2026-01-15T10:20:30.123Z"
}
field: "status" или "assignee".

Comment
json
{
  "id": 5,
  "ticketId": 1,
  "author": "ivanov",
  "text": "Взял в работу",
  "createdAt": "2026-01-15T11:00:00.000Z"
}
ErrorResponse
json
{ "error": "Поле title обязательно" }
Поле всегда называется error.

Enum-ы
Status
NEW, IN_PROGRESS, RESOLVED, CLOSED

Допустимые переходы:

Из	В
NEW	IN_PROGRESS, CLOSED
IN_PROGRESS	RESOLVED, NEW
RESOLVED	CLOSED, IN_PROGRESS
CLOSED	— (конечный)
Category
TECHNICAL_PROBLEM, ACCESS, EQUIPMENT, SOFTWARE, NETWORK, OTHER

Priority
LOW, MEDIUM, HIGH, CRITICAL

В query-параметрах enum-ы приводятся к верхнему регистру (?status=new допустимо). В теле JSON — строго по имени константы ("NEW").

API
Базовый URL: http://localhost:7070

GET /api/health
json
{ "status": "ok" }
POST /api/tickets → 201 Created
Создать заявку. Статус всегда NEW, assignee = null.

Request:

json
{
  "title": "Собрать требования",
  "description": "Описание задачи",
  "category": "SOFTWARE",
  "priority": "HIGH",
  "audience": "420",
  "author": "MG"
}
Поле	Обязательно	Ограничения
title	да	непустая после trim, ≤ 200
author	да	непустая после trim, ≤ 100
category	да	значение Category
description	нет	по умолчанию "", trim
priority	нет	по умолчанию MEDIUM
audience	нет	по умолчанию "", trim, ≤ 50
Ответ — Ticket. В историю пишется status: null → NEW (changedBy = author).

GET /api/tickets → 200 OK
Массив Ticket[], без пагинации. Все параметры опциональны; пустое значение = фильтр не задан.

Параметр	Тип	Поведение
status	Status	точное совпадение
category	Category	точное совпадение
priority	Priority	точное совпадение
audience	string	точное совпадение после trim; пустая строка игнорируется
assignee	string	сравнение без учёта регистра; null в заявке не матчится
q	string	регистронезависимый поиск подстроки в title и description
Недопустимый enum в query → 400.

GET /api/tickets/{id} → 200 OK
Возвращает Ticket. Не найдено → 404; id не число → 400.

PATCH /api/tickets/{id}/status → 200 OK
Request:

json
{
  "status": "IN_PROGRESS",
  "changedBy": "MG"
}
status обязателен;

changedBy обязателен, непустой, ≤ 100;

недопустимый переход → 409 Conflict.

Ответ — обновлённый Ticket (новый updatedAt, пересчитанный allowedStatuses). В историю пишется status: old → new.

PATCH /api/tickets/{id}/assignee → 200 OK
Request:

json
{
  "assignee": "ivanov",
  "changedBy": "MG"
}
assignee обязателен, непустой, ≤ 100;

changedBy обязателен, непустой, ≤ 100;

если assignee совпадает с текущим — возвращается текущий Ticket без записи в историю и без изменения updatedAt.

Ответ — обновлённый Ticket. В историю пишется assignee: old → new.

GET /api/tickets/{id}/history → 200 OK
Сначала проверяется существование заявки, затем возвращается HistoryEntry[]. Нет заявки → 404.

POST /api/tickets/{id}/comments → 201 Created
Request:

json
{
  "author": "ivanov",
  "text": "Взял в работу"
}
Поле	Обязательно	Ограничения
author	да	непустая после trim, ≤ 100
text	да	непустая после trim, ≤ 2000
Заявка должна существовать, иначе 404. Ответ — Comment.

GET /api/tickets/{id}/comments → 200 OK
Comment[]. Заявка должна существовать, иначе 404.

Ошибки
Формат тела: { "error": "текст" }.

Исключение	HTTP	Тело
ValidationException	400	{ "error": "..." }
JsonProcessingException	400	{ "error": "Некорректный JSON или недопустимое значение поля" }
NotFoundException	404	{ "error": "..." }
InvalidStatusTransitionException	409	{ "error": "Переход статуса X -> Y недопустим" }
любое другое Exception	500	{ "error": "Внутренняя ошибка сервера" }
Типовые сообщения валидации:

"Поле <field> обязательно"

"Поле <field> длиннее <N> символов"

"Тело запроса пустое"

"id должен быть числом"

"Недопустимое значение <name>: <raw>"

"Заявка с id=<id> не найдена"

Хранилище
data/helpdesk.json — единый JSON-файл, путь из DATA_FILE.

JsonFileStore читает файл при старте и сохраняет изменения.

In-memory реализации используются в AppConfig.createApp() (для тестов).

Примеры
Создать заявку
bash
curl -X POST http://localhost:7070/api/tickets \
  -H 'Content-Type: application/json' \
  -d '{
    "title": "Собрать требования",
    "description": "Описание задачи",
    "category": "SOFTWARE",
    "priority": "HIGH",
    "audience": "420",
    "author": "MG"
  }'
Сменить статус
bash
curl -X PATCH http://localhost:7070/api/tickets/1/status \
  -H 'Content-Type: application/json' \
  -d '{ "status": "IN_PROGRESS", "changedBy": "MG" }'
Назначить исполнителя
bash
curl -X PATCH http://localhost:7070/api/tickets/1/assignee \
  -H 'Content-Type: application/json' \
  -d '{ "assignee": "ivanov", "changedBy": "MG" }'
Добавить комментарий
bash
curl -X POST http://localhost:7070/api/tickets/1/comments \
  -H 'Content-Type: application/json' \
  -d '{ "author": "ivanov", "text": "Взял в работу" }'
Поиск
bash
curl 'http://localhost:7070/api/tickets?status=NEW&category=SOFTWARE&q=треб'
История
bash
curl http://localhost:7070/api/tickets/1/history
