# Тестирование

В backend применяются JUnit, Mockito и MockMvc; во frontend — Jest и React Testing Library. Локальные команды приведены в корневом [README.md](../README.md).

## Проверка CR-1 (FR-8, US-8)

Проверяем обновлённый путь решений по ожидающему обмену в `ExchangeRequestService`.

| Проверка | Исходное состояние | Действие | Ожидаемый результат |
|---|---|---|---|
| Принятие ожидающего запроса | Запрос `501` в `pending`; текущий пользователь — получатель `12` | Выполнить `acceptRequest(501)` | `true`; книги переходят новым владельцам со статусом `hidden` |
| Повторное принятие | Запрос уже завершён (`rejected`) | Выполнить `acceptRequest(501)` | `false`; книги не обновляются |
| Отклонение ожидающего запроса | Запрос `501` в `pending`; текущий пользователь — получатель `12`; книги `208` и `103` зарезервированы | Выполнить `rejectRequest(501)` | `true`; один условный переход в `rejected`; обе книги возвращаются в `available` с прежними владельцами |
| Повторное отклонение | Запрос уже завершён (`accepted`) | Выполнить `rejectRequest(501)` | `false`; условный SQL-переход не обновляет строку; книги не обновляются |
| Отмена ожидающего запроса | Запрос `501` в `pending`; текущий пользователь — инициатор `7` | Выполнить `cancelRequest(501)` | `true`; статус `cancelled`; книги возвращаются в `available` с прежними владельцами |
| Повторная отмена | Запрос уже завершён (`rejected`) | Выполнить `cancelRequest(501)` | `false`; книги не обновляются |

Автоматический набор: [`ExchangeRequestServiceTest`](../bookexchange_backend/src/test/java/com/bookexchange/backendjava/service/ExchangeRequestServiceTest.java). Команда:

```bash
cd bookexchange_backend && ./mvnw -Dtest=ExchangeRequestServiceTest test
```

Для успешного сценария тест проверяет разрешённое действие и вызовы изменения обеих книг; для терминального запроса проверяет отказ и отсутствие любых вызовов изменения книг. Условное обновление в репозитории используется также при принятии, чтобы параллельные accept/reject/cancel не могли перезаписать выбранное состояние.

Дополнительно [`ExchangeRequestDecisionIntegrationTest`](../bookexchange_backend/src/test/java/com/bookexchange/backendjava/controller/ExchangeRequestDecisionIntegrationTest.java) вызывает `POST /api/exchange/501/reject` через MockMvc: для `pending` ожидается `200`, для `accepted` — `400`, а обновления книг при ошибке не выполняются.
