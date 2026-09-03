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
| `EMPLOYEE` | Просматривает и выполняет назначенные ему задачи, создаёт личные задачи и может управлять задачей, только пока одновременно является её создателем и текущим исполнителем |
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

```text
React + Vite
     |
     | HTTP / JSON / multipart-form-data
     | Authorization: Bearer <JWT>
     v
Spring Boot REST API
     |
     | Spring Data JPA / Hibernate
     v
PostgreSQL
```

Backend построен по структуре controller-service-repository. DTO определяют
контракты API, Spring Security проверяет JWT и роли, а React-приложение
обращается к API через общий Axios-клиент.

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
- PostgreSQL
- Node.js `20.19+` или `22.12+`
- npm

Maven Wrapper уже включён в проект, поэтому устанавливать Maven отдельно не
требуется.

## Настройка

По умолчанию в `application.properties` указано следующее подключение к базе
данных:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/postgres
spring.datasource.username=postgres
spring.datasource.password=root
```

Создайте базу данных и пользователя PostgreSQL, соответствующих этим настройкам,
либо измените конфигурацию под своё окружение. Сейчас Hibernate автоматически
обновляет схему базы данных с помощью параметра
`spring.jpa.hibernate.ddl-auto=update`.

Создайте файл `.env` в корне репозитория:

```dotenv
JWT_SECRET=replace-with-a-random-secret-of-at-least-32-bytes
```

Сгенерировать подходящий секрет можно командой:

```bash
openssl rand -base64 32
```

Не добавляйте `.env` в Git. Этот файл уже указан в `.gitignore`.

По умолчанию frontend обращается к `http://localhost:8080`. Чтобы использовать
другой адрес backend, создайте `task-management-frontend/.env.local`:

```dotenv
VITE_API_URL=http://localhost:8081
```

## Локальный запуск

### 1. Запуск backend

Выполните из корневого каталога проекта:

```bash
./mvnw spring-boot:run
```

API будет доступен по адресу `http://localhost:8080`.

### 2. Запуск frontend

Откройте второй терминал и выполните:

```bash
cd task-management-frontend
npm ci
npm run dev
```

Откройте `http://localhost:5173` в браузере.

## Начальные пользователи

Если таблица `users` пустая, при запуске backend создаёт следующие тестовые
учётные записи:

| Роль | Электронная почта | Пароль |
| --- | --- | --- |
| Администратор | `admin@test.com` | `password` |
| Менеджер | `manager@test.com` | `password` |
| Сотрудник | `employee@test.com` | `password` |

Эти данные предназначены только для локальной разработки. Перед публикацией
приложения их необходимо заменить или удалить.

## Основные API-эндпоинты

| Метод | Эндпоинт | Описание |
| --- | --- | --- |
| `POST` | `/api/auth/register` | Регистрация сотрудника |
| `POST` | `/api/auth/login` | Аутентификация и получение JWT |
| `POST` | `/api/auth/logout` | Отзыв текущего JWT |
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
| `GET` | `/api/tasks/deadlines?from=YYYY-MM-DD&to=YYYY-MM-DD` | Получение персональных дедлайнов |
| `GET` | `/api/admin/dashboard?month=YYYY-MM` | Получение административной статистики |

Все запросы API, кроме регистрации, входа и получения аватаров, требуют заголовок:

```http
Authorization: Bearer <token>
```

## Хранение аватаров

Разрешена загрузка изображений JPEG, PNG и WebP размером до 5 МБ. Исходные байты
изображения сохраняются в колонке `users.avatar` PostgreSQL с типом `bytea`.
Также в базе данных хранятся MIME-тип файла и время обновления аватара.

Значение `avatarUrl`, например `/api/users/5/avatar`, не является путём к файлу
на диске. Это API-эндпоинт, который читает байты изображения из PostgreSQL и
возвращает их с соответствующим заголовком `Content-Type`. Если аватар отсутствует
или не загружается, frontend показывает инициалы пользователя.

## Тестирование и сборка

Запуск тестов backend:

```bash
./mvnw clean test
```

Проверка и production-сборка frontend:

```bash
cd task-management-frontend
npm run lint
npm run build
```

## Безопасность

- Пароли хешируются с помощью BCrypt.
- Срок действия JWT составляет 24 часа.
- При выходе сохраняется только SHA-256-хеш отозванного токена, а не исходный токен.
- Доступ к `/api/admin/**` разрешён только роли `ADMIN`.
- Авторизация на backend является основной защитой, а скрытие кнопок на frontend служит только для удобства интерфейса.
- CORS разрешает локальные адреса frontend: `localhost:5173` и `127.0.0.1:5173`.

## Лицензия

Лицензия пока не указана.
