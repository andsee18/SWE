# Архитектура

## Поток обработки решения по запросу обмена

Диаграмма показывает компоненты и связи, затронутые изменением [CR-1](02-validation.md#cr-1-запрет-повторного-отклонения-или-отмены-обмена).

- Исходник: [cr-1-pending-transition.puml](diagrams/cr-1-pending-transition.puml).
- Экспорт: [cr-1-pending-transition.png](diagrams/cr-1-pending-transition.png).

| Компонент | Файл / функция | Роль и изменение по CR-1 |
|---|---|---|
| Страница обменов React | `frontend/src/pages/Exchanges.js`, обработчики `handleReject` и `handleCancel` | Отправляет действие и показывает существующее сообщение об ошибке; контракт UI не меняется |
| API-клиент | `frontend/src/api/exchangeApi.js`, `rejectExchangeRequest` и `cancelExchangeRequest` | Вызывает endpoints отклонения/отмены; формат запроса не меняется |
| REST-контроллер | `bookexchange_backend/src/main/java/com/bookexchange/backendjava/controller/ExchangeRequestController.java`, `rejectExchangeRequest` и `cancelExchangeRequest` | Преобразует результат сервиса в `200` либо `400`; формат ответа не меняется |
| Сервис обменов | `bookexchange_backend/src/main/java/com/bookexchange/backendjava/service/ExchangeRequestService.java`, `acceptRequest`, `rejectRequest`, `cancelRequest`, `restoreBooks` | Проверяет участника; все три терминальных действия переходят из `pending` атомарно, изменения книг выполняются внутри транзакции |
| Репозиторий обменов | `bookexchange_backend/src/main/java/com/bookexchange/backendjava/repository/ExchangeRequestRepository.java`, `transitionPending` | Условно меняет статус только строки с `pending`; ноль обновлённых строк означает отказ |
| Сервис и репозиторий книг | `BookService.updateOwnerAndStatus`, `BookRepository.update` | Восстанавливают исходных владельцев и `available`; ошибка приводит к откату транзакции |
| Хранилище | SQLite: `exchange_requests`, `books` | Схема не меняется; условный переход защищает от повторного/конкурентного терминального действия |

Изменённые правила деталированы в [анализе CR-1](02-validation.md#cr-1-запрет-повторного-отклонения-или-отмены-обмена). Более широкий обзор модулей проекта находится в паспорте [docs/00-project.md](00-project.md).
