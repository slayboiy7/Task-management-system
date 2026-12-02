# Frontend Taskify

Клиент Taskify использует React, React Router, Vite и Axios. Для работы
нужен запущенный Spring Boot API. Подготовка окружения описана
в [корневом README](../README.md#локальный-запуск).

Из этого каталога выполните команды.

```bash
npm ci
npm run dev -- --strictPort
```

Откройте `http://localhost:5173`. По умолчанию API расположен на
`http://localhost:8080`. Для другого адреса скопируйте `.env.example`
в `.env.local` и задайте `VITE_API_URL`.

Для проверки кода и сборки выполните `npm run lint` и `npm run build`.
Сценарии для задач, профиля и дашборда перечислены
в [документации по проверкам](../docs/testing.md#frontend).
