# Help Desk API

Backend для системы заявок (help desk) на **Javalin 6**. Хранит заявки, комментарии и историю изменений в одном JSON-файле (или в памяти для тестов). Отдаёт REST API и статический фронтенд.

> **Kanban-доска (GitHub Pages):** https://nkalacev90-cloud.github.io/-3-/

## Стек

- Java 17
- Maven
- Javalin 6.7.0
- Jackson 2.18.2 (`jackson-databind`, `jackson-datatype-jsr310` для `Instant`)
- SLF4J Simple 2.0.16
- JUnit 5.11.4, `javalin-testtools`
- JaCoCo 0.8.12
- Хранилище: `data/helpdesk.json` (env `DATA_FILE`) или in-memory

## Требования

- JDK 17+
- Maven 3.9+

## Быстрый старт

```bash
git clone https://github.com/nkalacev90-cloud/-3-.git
cd --3-
mvn -q clean package
java -jar target/helpdesk.jar
```

Проверка:

```bash
curl http://localhost:7070/api/health
# {"status":"ok"}
```

- API: `http://localhost:7070/api/...`
- Встроенный фронтенд: `http://localhost:7070/`
- Kanban (GitHub Pages): `https://nkalacev90-cloud.github.io/-3-/`

> Ветка по умолчанию — `main`. Если работаете с `develop`: `git checkout develop`.

## Переменные окружения

| Переменная | По умолчанию | Описание |
|---|---|---|
| `PORT` | `7070` | Порт HTTP-сервера |
| `DATA_FILE` | `data/helpdesk.json` | Путь к JSON-файлу с данными |

## Сборка и запуск

### Сборка

```bash
mvn clean package
```

Результат:
- `target/helpdesk.jar` — исполняемый fat-jar (`Main-Class: ru.ithub.helpdesk.Main`), собирается `maven-shade-plugin`.
- `target/classes/` — классы.

### Запуск

```bash
java -jar target/helpdesk.jar
```

С переопределением окружения:

```bash
PORT=8080 DATA_FILE=/tmp/helpdesk.json java -jar target/helpdesk.jar
```

## Тесты и покрытие

```bash
mvn test        # только тесты
mvn verify      # тесты + отчёт JaCoCo
```

Отчёт покрытия: `target/site/jacoco/index.html`.

Тестовые зависимости: `junit-jupiter`, `javalin-testtools`. Для in-memory-тестов используется `AppConfig.createApp()`.

## Конфигурация приложения

`ru.ithub.helpdesk.config.AppConfig`:

- `createApp()` — приложение с in-memory репозиториями (для тестов; каждый вызов даёт чистое хранилище).
- `createApp(Path dataFile)` — приложение с хранением в JSON-файле.
- CORS: разрешён любой хост (`anyHost()`).
- Статика: `/public` из classpath, открывается на `/`.
- JSON: Jackson; даты — ISO-8601 (`WRITE_DATES_AS_TIMESTAMPS` отключён); неизвестные поля игнорируются (`FAIL_ON_UNKNOWN_PROPERTIES` отключён).

## Структура проекта

```
.
├── pom.xml                     — Maven-конфигурация (Java 17, Javalin, Jackson, shade, JaCoCo)
├── README.md                   — этот файл
├── API_CONTRACT_FRONTEND.md    — контракт API для фронтенда (точное имя уточнить)
├── FR and NFR                  — функциональные и нефункциональные требования
├── User Stories                — пользовательские истории
├── Ticket.json                 — пример заявки / фикстура
├── index.html                  — Kanban-фронтенд (GitHub Pages)
├── .github/workflows/          — CI (GitHub Actions)
└── src
    └── main
        ├── java/ru/ithub/helpdesk
        │   ├── Main.java
        │   ├── config
        │   │   ├── AppConfig.java
        │   │   └── JsonMapperFactory.java
        │   ├── controller
        │   │   ├── TicketController.java
        │   │   ├── CommentController.java
        │   │   ├── ErrorHandler.java
        │   │   └── Params.java
        │   ├── dto
        │   │   ├── CreateTicketRequest.java
        │   │   ├── ChangeStatusRequest.java
        │   │   ├── AssignRequest.java
        │   │   ├── TicketFilter.java
        │   │   ├── CreateCommentRequest.java
        │   │   └── ErrorResponse.java
        │   ├── exception
        │   │   ├── ValidationException.java
        │   │   ├── NotFoundException.java
        │   │   └── InvalidStatusTransitionException.java
        │   ├── model
        │   │   ├── Ticket.java
        │   │   ├── Status.java
        │   │   ├── Category.java
        │   │   ├── Priority.java
        │   │   ├── HistoryEntry.java
        │   │   └── Comment.java
        │   ├── repository
        │   │   ├── TicketRepository.java
        │   │   ├── CommentRepository.java
        │   │   ├── HistoryRepository.java
        │   │   ├── file/
        │   │   └── memory/
        │   └── service
        │       ├── TicketService.java
        │       ├── CommentService.java
        │       ├── HistoryService.java
        │       └── Validators.java
        └── resources
            └── public/           — встроенный статический фронтенд
```

## Модели

### Ticket

```json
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
```

- `allowedStatuses` — вычисляемое поле (только чтение): статусы, в которые заявку можно перевести сейчас.
- `assignee` может быть `null`.
- `description`, `audience` могут быть пустыми строками.

### HistoryEntry

```json
{
  "id": 10,
  "ticketId": 1,
  "field": "status",
  "oldValue": null,
  "newValue": "NEW",
  "changedBy": "MG",
  "changedAt": "2026-01-15T10:20:30.123Z"
}
```

`field`: `"status"` или `"assignee"`.

### Comment

```json
{
  "id": 5,
  "ticketId": 1,
  "author": "ivanov",
  "text": "Взял в работу",
  "createdAt": "2026-01-15T11:00:00.000Z"
}
```

### ErrorResponse

```json
{ "error": "Поле title обязательно" }
```

Поле всегда называется `error`.

## Enum-ы

### Status

`NEW`, `IN_PROGRESS`, `RESOLVED`, `CLOSED`

Допустимые переходы:

| Из | В |
|---|---|
| `NEW` | `IN_PROGRESS`, `CLOSED` |
| `IN_PROGRESS` | `RESOLVED`, `NEW` |
| `RESOLVED` | `CLOSED`, `IN_PROGRESS` |
| `CLOSED` | — (конечный) |

### Category

`TECHNICAL_PROBLEM`, `ACCESS`, `EQUIPMENT`, `SOFTWARE`, `NETWORK`, `OTHER`

### Priority

`LOW`, `MEDIUM`, `HIGH`, `CRITICAL`

> В query-параметрах enum-ы приводятся к верхнему регистру (`?status=new` допустимо). В теле JSON — строго по имени константы (`"NEW"`).

## API

Базовый URL: `http://localhost:7070`

> Полный контракт: [API_CONTRACT_FRONTEND.md](./API_CONTRACT_FRONTEND.md)

### `GET /api/health`

```json
{ "status": "ok" }
```

### `POST /api/tickets` → `201 Created`

Создать заявку. Статус всегда `NEW`, `assignee = null`.

Request:

```json
{
  "title": "Собрать требования",
  "description": "Описание задачи",
  "category": "SOFTWARE",
  "priority": "HIGH",
  "audience": "420",
  "author": "MG"
}
```

| Поле | Обязательно | Ограничения |
|---|---|---|
| `title` | да | непустая после trim, ≤ 200 |
| `author` | да | непустая после trim, ≤ 100 |
| `category` | да | значение `Category` |
| `description` | нет | по умолчанию `""`, trim |
| `priority` | нет | по умолчанию `MEDIUM` |
| `audience` | нет | по умолчанию `""`, trim, ≤ 50 |

Ответ — `Ticket`. В историю пишется `status: null → NEW` (`changedBy = author`).

### `GET /api/tickets` → `200 OK`

Массив `Ticket[]`, без пагинации. Все параметры опциональны; пустое значение = фильтр не задан.

| Параметр | Тип | Поведение |
|---|---|---|
| `status` | `Status` | точное совпадение |
| `category` | `Category` | точное совпадение |
| `priority` | `Priority` | точное совпадение |
| `audience` | string | точное совпадение после trim; пустая строка игнорируется |
| `assignee` | string | сравнение без учёта регистра; `null` в заявке не матчится |
| `q` | string | регистронезависимый поиск подстроки в `title` и `description` |

Недопустимый enum в query → `400`.

### `GET /api/tickets/{id}` → `200 OK`

Возвращает `Ticket`. Не найдено → `404`; `id` не число → `400`.

### `PATCH /api/tickets/{id}/status` → `200 OK`

Request:

```json
{
  "status": "IN_PROGRESS",
  "changedBy": "MG"
}
```

- `status` обязателен;
- `changedBy` обязателен, непустой, ≤ 100;
- недопустимый переход → `409 Conflict`.

Ответ — обновлённый `Ticket` (новый `updatedAt`, пересчитанный `allowedStatuses`). В историю пишется `status: old → new`.

### `PATCH /api/tickets/{id}/assignee` → `200 OK`

Request:

```json
{
  "assignee": "ivanov",
  "changedBy": "MG"
}
```

- `assignee` обязателен, непустой, ≤ 100;
- `changedBy` обязателен, непустой, ≤ 100;
- если `assignee` совпадает с текущим — возвращается текущий `Ticket` без записи в историю и без изменения `updatedAt`.

Ответ — обновлённый `Ticket`. В историю пишется `assignee: old → new`.

### `GET /api/tickets/{id}/history` → `200 OK`

Сначала проверяется существование заявки, затем возвращается `HistoryEntry[]`. Нет заявки → `404`.

### `POST /api/tickets/{id}/comments` → `201 Created`

Request:

```json
{
  "author": "ivanov",
  "text": "Взял в работу"
}
```

| Поле | Обязательно | Ограничения |
|---|---|---|
| `author` | да | непустая после trim, ≤ 100 |
| `text` | да | непустая после trim, ≤ 2000 |

Заявка должна существовать, иначе `404`. Ответ — `Comment`.

### `GET /api/tickets/{id}/comments` → `200 OK`

`Comment[]`. Заявка должна существовать, иначе `404`.

## Ошибки

Формат тела: `{ "error": "текст" }`.

| Исключение | HTTP | Тело |
|---|---|---|
| `ValidationException` | `400` | `{ "error": "..." }` |
| `JsonProcessingException` | `400` | `{ "error": "Некорректный JSON или недопустимое значение поля" }` |
| `NotFoundException` | `404` | `{ "error": "..." }` |
| `InvalidStatusTransitionException` | `409` | `{ "error": "Переход статуса X -> Y недопустим" }` |
| любое другое `Exception` | `500` | `{ "error": "Внутренняя ошибка сервера" }` |

Типовые сообщения валидации:

- `"Поле <field> обязательно"`
- `"Поле <field> длиннее <N> символов"`
- `"Тело запроса пустое"`
- `"id должен быть числом"`
- `"Недопустимое значение <name>: <raw>"`
- `"Заявка с id=<id> не найдена"`

## Хранилище

- `data/helpdesk.json` — единый JSON-файл, путь из `DATA_FILE`.
- `JsonFileStore` читает файл при старте и сохраняет изменения.
- In-memory реализации используются в `AppConfig.createApp()` (для тестов).

## Фронтенд

- Kanban-доска: https://nkalacev90-cloud.github.io/-3-/ — раздаётся GitHub Pages из репозитория (`index.html` в корне).
- Встроенный фронтенд: `src/main/resources/public`, открывается на `http://localhost:7070/`.
- Kanban ходит на локальный бэкенд `http://localhost:7070`; CORS разрешён (`anyHost()`), но бэкенд должен быть запущен.
- Требования и пользовательские истории: `FR and NFR`, `User Stories`.

## Ограничения и особенности

- Нет пагинации в `GET /api/tickets` — возвращаются все заявки, фильтрация выполняется в памяти.
- Нет аутентификации/авторизации.
- `author`, `assignee`, `changedBy` — произвольные строки, не проверяются на существование пользователя.
- `CLOSED` — конечный статус, выйти из него нельзя.
- `id` — последовательный `long`, генерируется репозиторием.
- Хранилище — один JSON-файл; конкурентная запись сериализуется (`synchronized` в сервисах).

## Примеры

### Создать заявку

```bash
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
```

### Сменить статус

```bash
curl -X PATCH http://localhost:7070/api/tickets/1/status \
  -H 'Content-Type: application/json' \
  -d '{ "status": "IN_PROGRESS", "changedBy": "MG" }'
```

### Назначить исполнителя

```bash
curl -X PATCH http://localhost:7070/api/tickets/1/assignee \
  -H 'Content-Type: application/json' \
  -d '{ "assignee": "ivanov", "changedBy": "MG" }'
```

### Добавить комментарий

```bash
curl -X POST http://localhost:7070/api/tickets/1/comments \
  -H 'Content-Type: application/json' \
  -d '{ "author": "ivanov", "text": "Взял в работу" }'
```

### Поиск

```bash
curl 'http://localhost:7070/api/tickets?status=NEW&category=SOFTWARE&q=треб'
```

### История

```bash
curl http://localhost:7070/api/tickets/1/history
```
