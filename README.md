# Taskify

Taskify — полнофункциональное приложение для управления задачами в небольшой
команде. Сотрудники могут работать со своими задачами и дедлайнами, менеджеры —
координировать команду, а администраторы — просматривать ежемесячную статистику
эффективности.

![Логотип Taskify](task-management-frontend/src/assets/branding/taskify-logo.png)

## Возможности

- Регистрация и JWT-аутентификация
- Выход из системы с постоянным отзывом токена
- Разграничение доступа для сотрудников, менеджеров и администраторов
- Создание, назначение, редактирование и удаление задач
- Изменение статусов задач
- Поиск, фильтрация, сортировка и пагинация
- Персональный календарь дедлайнов
- Редактирование профиля и загрузка аватара
- Ежемесячный дашборд администратора и рейтинг сотрудников
- Адаптивный интерфейс на React

## Роли

| Роль | Права |
| --- | --- |
| `EMPLOYEE` | Просматривает и выполняет назначенные ему задачи, создаёт личные задачи. Для редактирования и удаления должен быть автором и текущим исполнителем задачи |
| `MANAGER` | Просматривает все задачи, управляет ими и назначает задачи пользователям |
| `ADMIN` | Имеет права управления задачами и эксклюзивный доступ к административному дашборду |

Каждый пользователь может редактировать свой профиль и аватар. Новые
пользователи при регистрации получают роль `EMPLOYEE`.

## Технологии

### Backend

- Java 22
- Spring Boot 4.1
- Spring Web MVC
- Spring Security
- Spring Data JPA и Hibernate
- JJWT
- Jakarta Validation
- Maven

### Frontend

- React 19
- React Router
- Axios
- Lucide React
- Vite 8
- Oxlint

### Данные и тестирование

- PostgreSQL
- JUnit 5
- Mockito
- Spring Boot Test

## Архитектура

Backend построен по структуре controller-service-repository. DTO определяют
контракты API, Spring Security проверяет JWT и роли, а React-приложение
обращается к API через общий Axios-клиент.

Подробнее в [документации Taskify](docs/README.md). Порядок работы над
изменениями описан в [AGENTS.md](AGENTS.md).

## Структура проекта

```text
.
|-- src/main/java/.../System
|   |-- admin/       # API дашборда и ежемесячная статистика
|   |-- auth/        # Вход, регистрация и выход
|   |-- exception/   # Ответы REST API с ошибками
|   |-- security/    # JWT, обработчики доступа и отзыв токенов
|   |-- task/        # Задачи, репозиторий, сервис и контроллер
|   `-- user/        # Пользователи, профили, роли и аватары
|-- src/test/java/   # Тесты backend
|-- task-management-frontend/
|   `-- src/         # React-приложение
|-- pom.xml
`-- README.md
```

## Требования

- JDK 22
- Docker с Compose v2 для локальной PostgreSQL или установленный PostgreSQL
- Node.js `20.19+` или `22.12+`
- npm

Maven Wrapper уже включён в проект, поэтому устанавливать Maven отдельно не
требуется.

## Локальный запуск

```bash
test -f .env || cp .env.example .env
openssl rand -hex 32
```

Укажите сгенерированное значение в `JWT_SECRET`, если оно ещё не настроено.
При занятом порте `5432` измените `POSTGRES_PORT` в `.env`. Для новой
установки остальные параметры PostgreSQL берутся из шаблона.

```bash
./run-local.sh db
./run-local.sh backend
```

Из корня репозитория во втором терминале установите зависимости и запустите
frontend.

```bash
npm --prefix task-management-frontend ci
./run-local.sh frontend
```

Откройте `http://localhost:5173`. API доступен по `http://localhost:8080`.
Чтобы указать другой адрес API, скопируйте
`task-management-frontend/.env.example` в `task-management-frontend/.env.local`
и обновите `VITE_API_URL`. Локальные файлы с настройками игнорируются Git.

С установленным PostgreSQL пропустите команду `db` и укажите в `.env`
параметры существующего подключения. При отсутствии параметров backend
использует локальный PostgreSQL на порте `5432` с базой `postgres`,
пользователем `postgres` и паролем `root`. Для удалённой базы задайте
`SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` и
`SPRING_DATASOURCE_PASSWORD` в окружении.

Остановите frontend и backend через Ctrl+C. Команда `./run-local.sh stop-db`
останавливает Compose PostgreSQL с сохранением данных.

## Демонстрационные пользователи

Чтобы получить тестовые аккаунты для всех трёх ролей, запустите backend
с профилем `demo` на отдельной локальной базе с пустой таблицей `users`.

```bash
SPRING_PROFILES_ACTIVE=demo ./run-local.sh backend
```

| Роль | Электронная почта | Пароль |
| --- | --- | --- |
| Администратор | `admin@test.com` | `password` |
| Менеджер | `manager@test.com` | `password` |
| Сотрудник | `employee@test.com` | `password` |

При обычном запуске пользователи создаются через регистрацию. Аккаунты,
созданные в деморежиме, сохраняются в той БД, где был включён профиль.

## Основные API-эндпоинты

| Метод | Эндпоинт | Описание |
| --- | --- | --- |
| `POST` | `/api/auth/register` | Регистрация сотрудника |
| `POST` | `/api/auth/login` | Аутентификация и получение JWT |
| `POST` | `/api/auth/logout` | Отзыв текущего JWT |
| `GET` | `/api/users` | Список пользователей |
| `GET` | `/api/users/me` | Получение текущего профиля |
| `PUT` | `/api/users/me` | Обновление текущего профиля |
| `POST` | `/api/users/me/avatar` | Загрузка аватара в формате multipart |
| `DELETE` | `/api/users/me/avatar` | Удаление текущего аватара |
| `GET` | `/api/users/{id}/avatar` | Получение аватара пользователя |
| `GET` | `/api/tasks` | Поиск и пагинация задач |
| `POST` | `/api/tasks` | Создание задачи |
| `GET` | `/api/tasks/{id}` | Получение задачи |
| `PUT` | `/api/tasks/{id}` | Обновление задачи |
| `DELETE` | `/api/tasks/{id}` | Удаление задачи |
| `POST` | `/api/tasks/{id}/start` | Начало выполнения задачи |
| `POST` | `/api/tasks/{id}/complete` | Завершение задачи |
| `POST` | `/api/tasks/{id}/reopen` | Возврат завершённой задачи в работу |
| `GET` | `/api/tasks/deadlines?from=YYYY-MM-DD&to=YYYY-MM-DD` | Получение персональных дедлайнов |
| `GET` | `/api/admin/dashboard?month=YYYY-MM` | Получение административной статистики |

Все запросы API, кроме регистрации, входа и получения аватаров, требуют заголовок:

```http
Authorization: Bearer <token>
```

## Фильтрация и выполнение задач

`GET /api/tasks` принимает необязательные границы дедлайна `from` и `to`
в формате `YYYY-MM-DD`. Обе даты включаются в диапазон. На доске границы
задаются полями **From** и **To**.

Примеры для дня, календарной недели и месяца соответственно:

```http
GET /api/tasks?from=2026-12-17&to=2026-12-17
GET /api/tasks?from=2026-12-14&to=2026-12-20&completed=false
GET /api/tasks?from=2026-12-01&to=2026-12-31&completed=true
```

`completed=true` выбирает задачи в `DONE`, а `completed=false` —
`CREATED` и `IN_PROGRESS`. Без параметра доступны все статусы с учётом
остальных фильтров и прав пользователя.

После создания вызовите `/start`, затем `/complete`. Вызов `/reopen`
возвращает задачу в `IN_PROGRESS` и очищает `doneDateTime`.
Сотрудник может открыть только назначенную ему задачу. Для исполнителя
действует лимит в пять активных задач.

## Хранение аватаров

Разрешена загрузка изображений JPEG, PNG и WebP размером до 5 МБ. Исходные байты
изображения сохраняются в колонке `users.avatar` PostgreSQL с типом `bytea`.
Также в базе данных хранятся MIME-тип файла и время обновления аватара.

Значение `avatarUrl`, например `/api/users/5/avatar`, не является путём к файлу
на диске. Это API-эндпоинт, который читает байты изображения из PostgreSQL и
возвращает их с соответствующим заголовком `Content-Type`. Если аватар отсутствует
или не загружается, frontend показывает инициалы пользователя.

## Тестирование и сборка

Используйте отдельную PostgreSQL и заданный `JWT_SECRET` для полного
набора тестов и сборки backend.

```bash
./mvnw --batch-mode --no-transfer-progress clean verify
```

Проверка и production-сборка frontend:

```bash
cd task-management-frontend
npm run lint
npm run build
```

Ближайшие тесты и сценарии проверки есть в [docs/testing.md](docs/testing.md).

## Ручная публикация на Railway

Корневой [Dockerfile](Dockerfile) собирает React и включает его в JAR.
Spring Boot отдаёт сайт и `/api` по одному адресу. Для приложения нужна
отдельная PostgreSQL, а аватары продолжают храниться в её таблице `users`.

1. В [Railway](https://railway.com/) создайте пустой проект и добавьте
   сервис PostgreSQL и пустой сервис `Taskify`.
2. Откройте **Variables** у `Taskify` и добавьте переменные из блока ниже.
   Замените значение `JWT_SECRET` выводом `openssl rand -hex 32`.
   В ссылках на БД используйте имя её сервиса в Railway. В примере это `Postgres`.
3. С установленной [Railway CLI](https://docs.railway.com/cli) выполните
   из корня проекта `railway login`, `railway link` и
   `railway up --service Taskify`.
4. Откройте настройки `Taskify` и выберите **Networking → Generate Domain**.
   По полученной HTTPS-ссылке зарегистрируйте пользователя и создайте задачу.
   Проверьте обновление страницы внутри категории.

```dotenv
JWT_SECRET=replace-with-a-random-secret
SPRING_DATASOURCE_URL=jdbc:postgresql://${{Postgres.PGHOST}}:${{Postgres.PGPORT}}/${{Postgres.PGDATABASE}}
SPRING_DATASOURCE_USERNAME=${{Postgres.PGUSER}}
SPRING_DATASOURCE_PASSWORD=${{Postgres.PGPASSWORD}}
SERVER_FORWARD_HEADERS_STRATEGY=FRAMEWORK
```

Для публикации используйте обычный профиль Spring. Сборку образа можно
проверить командой `docker build -t taskify .`.

## Безопасность

- Пароли хешируются с помощью BCrypt.
- Срок действия JWT составляет 24 часа.
- При выходе сохраняется только SHA-256-хеш отозванного токена, а не исходный токен.
- Доступ к `/api/admin/**` разрешён только роли `ADMIN`.
- Авторизация на backend является основной защитой, а скрытие кнопок на frontend служит только для удобства интерфейса.
- CORS разрешает локальные адреса frontend: `localhost:5173` и `127.0.0.1:5173`.

## Лицензия

Лицензия пока не указана.
