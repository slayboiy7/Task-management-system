# Запрос задач

На примере `GET /api/tasks` видно, где проверяется сессия и где ограничивается
видимость задач для сотрудника.

```mermaid
sequenceDiagram
    participant UI as React
    participant API as Spring Security и REST
    participant Service as TaskService
    participant DB as PostgreSQL
    UI->>API: Фильтры и Bearer JWT
    API->>DB: Проверка отзыва и загрузка пользователя
    DB-->>API: Текущий пользователь и роль
    API->>Service: Фильтры и текущий пользователь
    Service->>DB: Поиск через TaskRepository
    DB-->>Service: Страница задач
    Service-->>API: Страница Task
    API-->>UI: JSON и X-Total-Count
```

Для `EMPLOYEE` сервис подставляет идентификатор текущего сотрудника в
фильтр исполнителя. Для других ролей применяется значение из запроса.
