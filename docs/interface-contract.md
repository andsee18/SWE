# Контракт программного интерфейса: вход пользователя

## 1. Назначение и трассировка

Описываемая операция — вход зарегистрированного пользователя в BookExchange. Она выдаёт access-токен для авторизованных запросов и устанавливает refresh-cookie для последующего обновления токена.

| Поле | Значение |
|---|---|
| Требование | [FR-2](01-requirements.md#21-функциональные-требования): пользователь может войти в аккаунт и завершить свою сессию |
| Сценарий | [US-2](01-requirements.md#3-пользовательские-сценарии): вход в аккаунт |
| Операция | `POST /api/auth/login` |
| Реализация | [`AuthController.login`](../bookexchange_backend/src/main/java/com/bookexchange/backendjava/controller/AuthController.java) |
| Использование клиентом | [`loginUser`](../frontend/src/api/authApi.js) |
| Проверка ошибки | [`login_InvalidCredentials_Returns401`](../bookexchange_backend/src/test/java/com/bookexchange/backendjava/controller/AuthControllerIntegrationTest.java) |

## 2. Вызов и входные данные

Вызывающая сторона — клиент BookExchange (экран входа) или другой HTTP-клиент. Локальный адрес backend по умолчанию: `http://localhost:5000`.

```http
POST /api/auth/login HTTP/1.1
Host: localhost:5000
Content-Type: application/json
Accept: application/json
```

Тело запроса — JSON-объект:

| Поле | Тип | Требование |
|---|---|---|
| `username` | строка | Имя существующего аккаунта; обязательно для корректного вызова |
| `password` | строка | Пароль этого аккаунта; обязательно для корректного вызова |

Для входа передаются имя и пароль, использованные при регистрации. Дополнительные поля не нужны; контракт не задаёт допустимые длину и формат имени или пароля. Операция доступна без предварительной авторизации. Реализация не содержит отдельной проверки обязательности полей через Bean Validation, поэтому клиент должен передавать оба непустых значения, а поведение при пропущенных полях не является гарантированным контрактом.

## 3. Результат

### Успех

При верных учётных данных возвращается `200 OK` и JSON:

| Поле | Тип | Значение |
|---|---|---|
| `accessToken` | строка | Подписанный JWT для авторизованных запросов |
| `tokenType` | строка | `Bearer` |
| `userId` | число | Идентификатор пользователя |
| `role` | строка | Роль пользователя; если значение `null` — `USER` |

Также устанавливается cookie `refreshToken`: `HttpOnly`, путь `/api/auth`, `SameSite=Strict`, срок действия 30 дней (`Max-Age=2592000`). В текущей конфигурации `Secure` выключен, поэтому это поведение предназначено для локального HTTP-запуска, а не для production HTTPS.

### Характерная ошибка: неверные учётные данные

Если имя пользователя не найдено или пароль неверен, возвращается `401 Unauthorized` и JSON:

```json
{
  "error": "Invalid credentials"
}
```

Access-токен и успешная авторизация при этом не выдаются.

## 4. Примеры

Примеры используют локальный backend. Успешный пример предполагает, что аккаунт `anna_reader` заранее зарегистрирован с указанным паролем.

### Успешный вход

Запрос:

```bash
curl -i http://localhost:5000/api/auth/login \
  -H 'Content-Type: application/json' \
  -H 'Accept: application/json' \
  -d '{"username":"anna_reader","password":"BookSwap42!"}'
```

Ожидается `HTTP/1.1 200`, JSON с `accessToken`, `tokenType: "Bearer"`, `userId` и ролью этого аккаунта, а также заголовок `Set-Cookie` с refresh-cookie. Значение токена, ID и роль зависят от созданного аккаунта и поэтому в примере не фиксируются.

### Ошибка входа

Запрос с неверным паролем:

```bash
curl -i http://localhost:5000/api/auth/login \
  -H 'Content-Type: application/json' \
  -H 'Accept: application/json' \
  -d '{"username":"anna_reader","password":"wrong-pass"}'
```

Ожидается `HTTP/1.1 401` и тело:

```json
{"error":"Invalid credentials"}
```
