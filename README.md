# BookExchange

Веб-приложение для обмена книгами между пользователями. Это собственный проект автора `andsee18`, ранее опубликованный в [andsee18/full_stack_book_exchange](https://github.com/andsee18/full_stack_book_exchange); исходная версия — коммит `9351c4ceb3bd4ac582c859e680a0f0f7c76af1ae`. Учебная работа ведётся в репозитории [andsee18/SWE](https://github.com/andsee18/SWE).

## Запуск

Запуск проверен с Docker Engine 29.1.3 и Docker Compose 2.40.3; используется Ubuntu 24.04.5 LTS. На чистом клоне нужны Docker Engine, Docker Compose v2 и `curl`.

```bash
cp .env.example .env
docker compose up --build -d
docker compose ps
bash scripts/check-launch.sh
```

Сценарий проверки: откройте `http://localhost` и убедитесь, что отображается каталог BookExchange; затем запустите скрипт — он проверяет HTTP-ответы фронтенда и backend endpoint `/api/books/robots.txt`. Backend API доступен на `http://localhost:5000`, LocalStack S3 — на `http://localhost:4566`.

Остановка: `docker compose down`. SQLite хранится в Docker volume `backend-data`; `docker compose down -v` удалит и эти данные.

Версии проекта: Java 21.0.13.1, Spring Boot 3.3.0, Maven Wrapper 3.9.11, Node.js 20.20.2, npm 10.8.2, frontend lockfile v3, Docker Engine 29.1.3 и Docker Compose 2.40.3. Docker-образы JDK/JRE, Node, Nginx и LocalStack закреплены по digest в Dockerfile и Compose. Зависимости frontend фиксируются `frontend/package-lock.json`; backend версии управляются `pom.xml` и Spring Boot BOM.

## Проверки и текущее состояние

В backend есть JUnit/Mockito/MockMvc тесты, во frontend — Jest/React Testing Library. Для локальной проверки при наличии Java 21 и Node.js 20:

```bash
cd bookexchange_backend && ./mvnw test
cd ../frontend && npm ci && npm test -- --watchAll=false && npm run build
```

GitHub Actions workflow `.github/workflows/main.yml` запускается при открытии или обновлении pull request в `main`: он выполняет backend- и frontend-тесты, а также production-сборку frontend. Frontend production build может выводить предупреждения ESLint в `Exchanges.js` и `Register.js`.

Проверка по инструкции выполнена 11.12.2026 на Ubuntu 24.04.5 LTS: отдельный свежий git-клон, новый Docker Compose проект и пустой volume. Проверил автоматизированный Copilot coding agent: собрал образы, дождался healthy backend/LocalStack и успешно запустил `scripts/check-launch.sh` (frontend и backend HTTP). Проверка выполнена в контейнерном окружении, а не другим участником команды.

Паспорт, структура проекта, карта функций, наблюдения и план на семестр: [docs/00-project.md](docs/00-project.md). Исходный репозиторий не содержал LICENSE; в этом репозитории добавлена лицензия MIT на оригинальные исходники и документацию автора. Сторонние зависимости и перечисленные frontend медиафайлы исключены из её области действия; для них действуют права соответствующих владельцев.

## Статус требований

Актуальные формулировки и критерии приёмки находятся в [docs/01-requirements.md](docs/01-requirements.md). Статус ниже отражает базовую оценку в ЛР-2 и будет уточняться в следующих работах.

| ID | Краткая формулировка | Приоритет | Состояние |
|---|---|---|---|
| FR-1 | Регистрация пользователя | Обязательно | Нужно доработать |
| FR-2 | Вход и выход из аккаунта | Обязательно | Нужно доработать |
| FR-3 | Поиск и фильтрация каталога | Обязательно | Нужно доработать |
| FR-4 | Просмотр книги и профиля владельца | Обязательно | Уже есть |
| FR-5 | Управление своими книгами и обложкой | Обязательно | Нужно доработать |
| FR-6 | Автозаполнение через Google Books | Желательно | Уже есть |
| FR-7 | Создание и просмотр запросов обмена | Обязательно | Нужно доработать |
| FR-8 | Принятие, отклонение и отмена обмена | Обязательно | Нужно доработать |
| FR-9 | Обновление профиля и пароля | Желательно | Нужно доработать |
| FR-10 | Оценка участника принятого обмена | Желательно | Уже есть |

## Синхронизация с upstream

Для синхронизации добавьте исходный проект как `upstream` (команду нужно выполнить один раз в своём клоне), затем получайте новые изменения:

```bash
git remote add upstream https://github.com/andsee18/full_stack_book_exchange.git
git fetch upstream
git log --oneline HEAD..upstream/main
```

После проверки изменения следует перенести в рабочую ветку отдельным merge/cherry-pick, проверить запуск и создать pull request в `main`. Не вливайте upstream напрямую: сначала проверьте изменения и возможные конфликты с материалами лабораторных.

## Структура репозитория

- `bookexchange_backend/` — Spring Boot API и backend-тесты.
- `frontend/` — React-клиент, тесты и конфигурация Nginx.
- `docs/` — паспорт проекта и материалы лабораторных работ.
- `src/`, `tests/` — зарезервированы под согласованную структуру курса; исходная монорепозитория сохраняет собственные каталоги frontend/backend.
- `docker-compose.yml` — локальные сервисы frontend, backend и LocalStack.
