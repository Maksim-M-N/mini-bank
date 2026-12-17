# Mini Bank

REST API на Java 21, Spring Boot 4.2.1, Spring Data JPA и PostgreSQL. Приложение переводит деньги между счетами, меняет их статус, строит отчёты и записывает события в журнал аудита.

## Запуск

Нужны JDK 21, Maven 3.9 и работающий PostgreSQL с утилитами `createdb` и `psql`. Команды ниже рассчитаны на PowerShell и выполняются из корня проекта. Проверьте через `mvn -version`, что Maven использует JDK 21.

### 1. Подготовьте пустую базу

Для примера используется отдельная локальная база `mini_bank_demo`. Если уже есть подготовленная база со схемой проекта, пропустите этот шаг и укажите её имя в `DB_URL`.

```powershell
createdb -h localhost -p 5432 -U postgres -E UTF8 mini_bank_demo
```

После успешного создания базы выполните оба скрипта в одной транзакции.

```powershell
$env:PGCLIENTENCODING = "UTF8"
psql -h localhost -p 5432 -U postgres -d mini_bank_demo -v ON_ERROR_STOP=1 -1 -f src/main/resources/schema.sql -f src/main/resources/data.sql
```

[Схема](src/main/resources/schema.sql) создаёт таблицы и индексы. [Демонстрационные данные](src/main/resources/data.sql) добавляют клиентов, счета и переводы. Выполняйте скрипты один раз на пустой базе. При запуске Hibernate проверяет схему (`ddl-auto: validate`), автозапуск SQL отключён.

### 2. Задайте подключение и запустите приложение

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/mini_bank_demo"
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = (Get-Credential -UserName $env:DB_USERNAME -Message "Пароль PostgreSQL").GetNetworkCredential().Password
mvn spring-boot:run
```

Переменные действуют в текущем терминале. При запуске из IntelliJ IDEA задайте их в **Run → Edit Configurations → Environment variables** для `MiniBankApplication`. В [application.yml](src/main/resources/application.yml) без переопределения адрес указывает на `localhost:5432/mydb`. Задавайте свой пароль через окружение.

Для сборки и запуска JAR можно использовать те же переменные.

```powershell
mvn package
java -jar target/mini-bank-spring-1.0-SNAPSHOT.jar
```

### 3. Проверьте перевод

Откройте второй терминал PowerShell. Убедитесь, что приложение отвечает, и прочитайте баланс первого счёта.

```powershell
$base = "http://localhost:8080"
$api = "$base/api/v1"
Invoke-RestMethod "$base/actuator/health"
Invoke-RestMethod "$api/accounts/40817810000000000001"
```

Ожидаемый статус приложения — `UP`. Следующий запрос изменит балансы двух учебных счетов.

```powershell
$body = @{
    fromAccountNumber = "40817810000000000001"
    toAccountNumber   = "40817810000000000006"
    amount            = 80.00
    comment           = "Возврат долга"
} | ConvertTo-Json

Invoke-RestMethod -Method Post -Uri "$api/transfers" -ContentType "application/json; charset=utf-8" -Body $body
Invoke-RestMethod "$api/accounts/40817810000000000001"
Invoke-RestMethod "$api/accounts/40817810000000000006"
Invoke-RestMethod "$api/reports/accounts/40817810000000000006/history"
Invoke-RestMethod "$api/audit-events/account/40817810000000000001"
```

После первого перевода на свежих данных ожидается `201 Created` и статус `SUCCESS`. Баланс счёта № 1 уменьшится с 15 000,50 до 14 920,50 RUB, а счёта № 6 вырастет с 980 до 1 060 RUB. В истории получателя перевод будет входящим (`INCOMING`). Повторный POST создаст ещё один перевод.

## API

Базовый путь — `/api/v1`. В путях `accountId` — числовой ID записи, `accountNumber` — строковый банковский номер. В демонстрационных данных ID `1` соответствует номеру `40817810000000000001`.

### Счета

| Метод | Путь | Результат |
|---|---|---|
| GET | `/accounts/{accountNumber}` | Счёт с данными владельца |
| GET | `/accounts/client/{clientId}` | Счета клиента |
| GET | `/accounts/active` | Активные счета |
| GET | `/accounts/blocked` | Заблокированные счета |
| GET | `/accounts?currency=RUB` | Счета в валюте RUB, USD или EUR |
| GET | `/accounts/search?minBalance=1000` | Баланс строго больше порога |
| PATCH | `/accounts/{accountId}/status` | Изменение статуса, ответ `204 No Content` |

Тело PATCH — `{"status":"BLOCKED"}`. Доступны `ACTIVE`, `BLOCKED`, `CLOSED`. Закрыть можно только счёт с нулевым балансом.

### Переводы

| Метод | Путь | Результат |
|---|---|---|
| POST | `/transfers` | Перевод по номерам счетов, пример выше |
| GET | `/transfers/account/{accountId}` | Все переводы счёта |
| GET | `/transfers/account/{accountId}/outgoing` | Исходящие |
| GET | `/transfers/account/{accountId}/incoming` | Входящие |
| GET | `/transfers/successful` | Успешные |
| GET | `/transfers/without-comment` | Переводы с `NULL` в комментарии |
| GET | `/transfers/large?minAmount=100000` | Сумма строго больше порога |

В POST обязательны `fromAccountNumber`, `toAccountNumber` и `amount`. Номер счёта содержит до 34 символов. Необязательный `comment` — до 255 символов. Сумма должна быть положительной, с точностью до сотых и в пределах `bank.transfer.max-amount` (по умолчанию 1 000 000). Нужны два разных активных счёта и достаточный остаток у отправителя. Оставляйте `bank.transfer.allow-same-currency-only` включённым, так как конвертации валют в проекте нет.

### Отчёты

| Метод | Путь | Результат |
|---|---|---|
| GET | `/reports/clients/{clientId}/accounts` | ФИО и счета клиента |
| GET | `/reports/accounts/{accountNumber}/history` | История с направлением относительно указанного счёта |
| GET | `/reports/clients/balance-summary` | Количество счетов, общий и средний баланс по клиентам |
| GET | `/reports/clients/rich?minTotalBalance=500000` | Клиенты с общей суммой выше порога |
| GET | `/reports/accounts/with-transfers` | Счета, участвовавшие хотя бы в одном переводе |

Сводка включает клиентов без счетов. Для них сумма равна нулю, средний баланс — `null`. В отчёте по счетам пустой список возвращается с `clientFullName: null`. Оба агрегированных отчёта суммируют числовые остатки разных валют без пересчёта по курсу. Это ограничение учебных данных.

### Аудит

| Метод | Путь | Результат |
|---|---|---|
| GET | `/audit-events?page=0&size=20` | Страница событий, начиная с нулевой страницы |
| GET | `/audit-events?eventType=TRANSFER_FAILED` | Список событий указанного типа без пагинации |
| GET | `/audit-events/account/{accountNumber}` | События по номеру счёта |
| GET | `/audit-events/failed` | Неуспешные события |

Запись управляется настройкой `bank.audit.enabled`. Приложение создаёт события `TRANSFER_SUCCESS`, `TRANSFER_FAILED` и `ACCOUNT_STATUS_CHANGED`. Переводы привязаны к номеру отправителя. Для просмотра входящих переводов используйте историю получателя. Вставки из `data.sql` не создают событий.

### Ошибки и диагностика

- `400` — ошибка параметров или тела запроса, недопустимая сумма, перевод на тот же счёт.
- `404` — запрошенный счёт не найден.
- `409` — недостаточно средств, счёт неактивен, валюты не совпадают или попытка закрыть счёт с ненулевым остатком.

Обработанные ошибки содержат поля `timestamp`, `status`, `error`, `message` и `path`. Для диагностики доступны `/actuator/health`, `/actuator/info` и `/actuator/metrics` вне префикса API.

## Как проходит перевод

1. Контроллер валидирует JSON и через маппер создаёт `TransferCommand`.
2. В одной транзакции `TransferService` запрашивает блокировки обоих счетов в порядке возрастания их номеров. Порядок блокировки одинаков для встречных переводов.
3. Счета выполняют `withdraw` и `deposit`. Hibernate сохраняет изменения балансов управляемых сущностей. Сервис сохраняет перевод и публикует событие.
4. После фиксации транзакции слушатель обрабатывает успешное событие. При исключении внутри операции сервис публикует событие ошибки и повторно выбрасывает исключение. Слушатель обрабатывает это событие после отката. Аудит записывается в отдельной транзакции. Ошибки HTTP-валидации до входа в сервис в этот журнал не попадают.

## Тесты

```powershell
mvn test
```

- [AccountTest](src/test/java/mikhailov/dev/domain/AccountTest.java) проверяет операции со счётом, ограничения суммы и условия закрытия.
- [TransferServiceTest](src/test/java/mikhailov/dev/service/TransferServiceTest.java) проверяет оба направления перевода, порядок обращений к репозиторию, лимит, остаток, валюты и публикацию событий.

Для этих тестов PostgreSQL не требуется. Репозитории заменены моками. Блокировки строк, откат в БД и выполнение SQL нужно проверять отдельно на PostgreSQL.
