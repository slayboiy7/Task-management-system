# Проверки Taskify

## Backend

Из корня репозитория запустите полный набор тестов и сборку с отдельной
PostgreSQL и заданным `JWT_SECRET`.

```bash
./mvnw --batch-mode --no-transfer-progress clean verify
```

`TaskManagementSystemApplicationTests` и `TaskApiTest` загружают Spring-контекст
с PostgreSQL. `TaskApiTest` отправляет запросы через MockMvc с JWT, создаёт
свои данные и откатывает транзакцию после каждого теста. Все тесты находятся
в пакете `slayboiy.Task_Management.System.tests` под `src/test/java`.
Для проверок без PostgreSQL можно запустить:

```bash
./mvnw -Dtest=TaskServicePermissionsTest,AdminDashboardServiceTest,TokenRevocationServiceTest,DataSeederProfileTest,FrontendRoutingTest test
```

| Тест | Что покрывает |
| --- | --- |
| `TaskApiTest` | CRUD, завершение и повторное открытие, диапазоны дедлайнов, фильтр `completed`, ответы 400, 403 и 404 |
| `TaskManagementSystemApplicationTests` | Запуск Spring-контекста с PostgreSQL |
| `TaskServicePermissionsTest` | Авторство, назначение, смена исполнителя и сочетания ролей при управлении задачами |
| `AdminDashboardServiceTest` | Рейтинг за месяц, метрики сроков и пользователи без завершённых задач |
| `TokenRevocationServiceTest` | Сохранение хеша действующего токена и обработка истёкшего |
| `DataSeederProfileTest` | Включение заполнения демоданными только в профиле `demo` |
| `FrontendRoutingTest` | Открытие страниц React по прямой ссылке и защита API от анонимного доступа |

## Frontend

```bash
cd task-management-frontend
npm ci
npm run lint
npm run build
```

Для frontend настроены Oxlint и сборка Vite. Для изменения поведения
пройдите соответствующий сценарий в браузере с тестовыми данными.

| Область | Ручной сценарий |
| --- | --- |
| Права и задачи | Создать задачу менеджером и назначить сотруднику. Проверить видимость и доступные действия у назначенного и другого сотрудника. |
| Дедлайны | Создать задачу с дедлайном на границе выбранного месяца. Сверить день в календаре и результат API для диапазона. |
| Профиль | Изменить имя, загрузить и удалить небольшой PNG. Проверить обновление аватара и возврат инициалов. |
| Дашборд | Завершить задачу с дедлайном, открыть нужный месяц как администратор и проверить доступ от лица сотрудника. |
| Сессия | Войти, выполнить запрос к профилю, выйти и проверить, что прежний токен получает 401 при запросе профиля. |

## Окружение и diff

```bash
bash -n run-local.sh
docker compose --env-file .env.example config --quiet
git status --short
git diff --check
```
