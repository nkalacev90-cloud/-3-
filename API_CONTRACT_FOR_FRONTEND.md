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

### 2. Получить все заявки
`GET app/tickets` →

Можно искать по фильтрам:
Получить все завявки с нужным статусом:
`GET app/tickets?status=<status>`` .
какие могут быть статусы:


Получить все завявки с нужным категорией:
`GET app/tickets?category=<category>``
какие могут быть категории:

