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
  "assignee": "ivanov"
}
