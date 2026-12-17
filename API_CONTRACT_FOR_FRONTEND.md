# API Contract — Help Desk (Frontend ↔ Backend)

**Base URL:** `http://localhost:7070` (порт из env `PORT`, по умолчанию `7070`)

**Формат:** `application/json`

**Бэкенд:** Javalin, пакет `ru.ithub.helpdesk`

**Хранилище:** `data/helpdesk.json` (путь из env `DATA_FILE`)

## Эндпоинты

### 1. Создать тикет
`POST /api/tickets` → `201 Created`

Request (`CreateTicketRequest`):

```json
{
  "title": "Собрать функциональные и нефункциональные требования",
  "description": "Описание задачи",
  "category": "ANALYTICS",
  "priority": "HIGH",
  "audience": "420",
  "author" : "MG"
}
```

### 2. Получить все заявки
`GET app/tickets` →

Получить заявку по id: `/api/tickets/{id}`

#### Можно искать по фильтрам:

Получить все заявки с нужным статусом: `GET app/tickets?status=<status>` .

какие могут быть статусы: `NEW, IN_PROGRESS, RESOLVED, CLOSED`


Получить все завявки с нужным категорией:
`GET app/tickets?category=<category>`

какие могут быть категории:
```
    TECHNICAL_PROBLEM,
    ACCESS,
    EQUIPMENT,
    SOFTWARE,
    NETWORK,
    OTHER
```

Получить все завявки с нужным приоритетом:
`GET app/tickets?priority=<priority>`
какие могут быть приоритеты:
```
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL
```
Получить все заявки по аудитории:
`GET app/tickets?audience=<audience>`

Получить все заявки по ответственному лицу:
`GET app/tickets?assignee=<assignee>`

Найти все заявки, если в названии или описании есть нужные слова:
`GET app/tickets?q=<q>`
где q = искомая строка\слово


### 3. Редактировать заявки

Поменять статус: `PATCH /api/tickets/{id}/status`

```json
{
  "status": "RESOLVED",
  "changedBy": "моё"
}
```

Поменять ответственное лицо: `PATCH /api/tickets/{id}/assignee`

```json
{
  "assignee": "LOW",
  "changedBy": "моё"
}
```

Посмотреть историю измненей по заявке: `GET /api/tickets/{id}/history`

### 4. Добавить комментарий

`POST /api/tickets/{id}/comments`

```json
{
  "author": "Вася",
  "text": "моё золото"
}
```
### 4. Получить комментарии по заявке

`GET /api/tickets/{id}/comments`
