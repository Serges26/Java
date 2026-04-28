# Tic-Tac-Toe Backend

Backend-приложение для игры в крестики-нолики, написанное на **Java 21** с использованием **Spring Boot**, **Spring Web**, **Spring Data JPA**, **Spring Security** и **PostgreSQL**.

Проект реализует не просто игровую логику, а полноценный серверный backend: регистрацию пользователей, авторизацию, создание игр, хранение состояния партий в базе данных, игру против компьютера, игру между двумя пользователями, проверку корректности ходов, определение победителя и REST API для взаимодействия с приложением.

---

## О проекте

Этот проект — backend для игры в крестики-нолики. Пользователь взаимодействует с сервером через HTTP-запросы. Сервер хранит пользователей и игры в PostgreSQL, проверяет авторизацию, контролирует состояние партии и возвращает результат в формате JSON.

В проекте реализованы два режима игры:

- **VS_COMPUTER** — игра пользователя против компьютера;
- **VS_USER** — игра двух пользователей друг против друга.

Игровое поле представляет собой матрицу `3x3`, где:

```text
0  = пустая клетка
1  = крестик, CROSS
-1 = нолик, ZERO
```

Пример поля:

```json
{
  "cells": [
    [1, 0, 0],
    [0, -1, 0],
    [0, 0, 0]
  ]
}
```

---

## Что было реализовано

В рамках проекта я реализовал:

- REST API для работы с игрой;
- регистрацию пользователей;
- авторизацию через Basic Auth;
- собственный фильтр авторизации `AuthFilter`;
- настройку Spring Security через `SecurityFilterChain`;
- хранение пользователей в PostgreSQL;
- хранение игр в PostgreSQL;
- JPA-сущности для пользователей и игр;
- репозитории на основе `CrudRepository`;
- разделение проекта на слои `web`, `domain`, `datasource`;
- мапперы между web-моделями, domain-моделями и datasource-моделями;
- создание игры в режиме против компьютера;
- создание игры в режиме двух пользователей;
- список доступных игр, к которым может присоединиться второй игрок;
- подключение второго игрока к игре;
- контроль очередности ходов;
- запрет хода не в свою очередь;
- запрет изменения уже занятых клеток;
- запрет изменения чужих ходов;
- проверку победы по строкам, столбцам и диагоналям;
- проверку ничьей;
- сохранение финального состояния игры;
- обработку игровых ошибок через `GlobalExceptionHandler`;

---

## Используемые технологии

### Java 21

Основной язык проекта. На Java реализована бизнес-логика, модели, сервисы, контроллеры, фильтры, мапперы и работа с базой данных.

### Spring Boot 3.3.2

Используется как основа backend-приложения. Spring Boot запускает сервер, поднимает embedded Tomcat, подключает зависимости и упрощает конфигурацию приложения.

### Spring Web

Используется для создания REST API. Контроллеры принимают HTTP-запросы и возвращают JSON-ответы.

Основные контроллеры:

- `AuthController` — регистрация и авторизация;
- `GameController` — создание игр, ходы, подключение к игре, получение игры;
- `UserController` — получение пользователя по UUID.

### Spring Data JPA

Используется для работы с базой данных через репозитории. Вместо ручного написания SQL-запросов используются интерфейсы:

- `GameRepository`;
- `UserRepository`.

Они наследуются от `CrudRepository` и позволяют сохранять, искать и обновлять сущности.

### Hibernate

Hibernate используется как реализация JPA. С его помощью Java-классы связываются с таблицами PostgreSQL.

В проекте есть JPA-сущности:

- `DsUser` — пользователь;
- `DsGame` — игра;
- `DsBoard` — embedded-модель игрового поля.

### PostgreSQL

PostgreSQL используется как основная база данных. В ней хранятся:

- зарегистрированные пользователи;
- игровые партии;
- UUID игроков;
- режим игры;
- текущее состояние игры;
- игровое поле;
- победитель или пользователь, чей сейчас ход.

Основные таблицы:

```text
users
games
```

### Spring Security

Spring Security используется для защиты endpoint-ов. В проекте отключены стандартные form login и стандартный httpBasic, а авторизация обрабатывается собственным фильтром.

Доступ без авторизации разрешён только к:

```text
POST /auth/signup
POST /auth/login
```

Все остальные endpoint-ы требуют заголовок:

```http
Authorization: Basic <base64(login:password)>
```

### Basic Auth

Для авторизации используется Basic Auth. Клиент передаёт логин и пароль в заголовке `Authorization`, а сервер декодирует строку, проверяет пользователя в базе данных и кладёт UUID пользователя в `SecurityContext`.

Пример:

```text
sergey:12345
```

В base64:

```text
c2VyZ2V5OjEyMzQ1
```

Итоговый заголовок:

```http
Authorization: Basic c2VyZ2V5OjEyMzQ1
```

### Gradle

Gradle используется для сборки и запуска проекта. В проекте используется Kotlin DSL:

```text
build.gradle.kts
settings.gradle.kts
```

Запуск приложения выполняется через:

```bash
./gradlew bootRun
```

### Jackson

Jackson используется для сериализации и десериализации JSON. Также через `ObjectMapper` реализован JPA-конвертер `BoardCellsConverter`, который сохраняет двумерный массив игрового поля `int[][]` в PostgreSQL как JSON-строку в колонке `cells`.


## Архитектура проекта

Проект разделён на несколько слоёв.

```text
src/main/java
├── app
├── di
├── domain
├── datasource
└── web
```

### `app`

Содержит главный класс приложения:

```text
TicTacToeApplication.java
```

Через него запускается Spring Boot-приложение.

### `web`

Слой взаимодействия с внешним миром. Здесь находятся REST-контроллеры, web-модели, фильтр авторизации, обработчик ошибок и маппер.

Основные файлы:

```text
web/controller/AuthController.java
web/controller/GameController.java
web/controller/UserController.java
web/filter/AuthFilter.java
web/error/GlobalExceptionHandler.java
web/mapper/WebDomainMapper.java
web/model/WebGame.java
web/model/WebBoard.java
web/model/WebUser.java
web/model/SignUpRequest.java
```

### `domain`

Доменный слой. Здесь описана основная логика и бизнес-модели приложения.

Основные модели:

```text
DomainGame
DomainBoard
DomainUser
GameMode
GameState
GameStateType
GameStatus
PlayerMark
```

Основные сервисные интерфейсы и правила:

```text
GameService
UserService
AuthService
GameRules
```

### `datasource`

Слой работы с базой данных. Здесь находятся JPA-сущности, репозитории, реализации сервисов и мапперы между domain и datasource.

Основные файлы:

```text
datasource/model/DsGame.java
datasource/model/DsUser.java
datasource/model/DsBoard.java
datasource/repository/GameRepository.java
datasource/repository/UserRepository.java
datasource/service/GameServiceImpl.java
datasource/service/UserServiceImpl.java
datasource/service/AuthServiceImpl.java
datasource/mapper/DomainDsMapper.java
datasource/mapper/UserDsMapper.java
datasource/converter/BoardCellsConverter.java
```

### `di`

Содержит конфигурацию безопасности:

```text
di/SecurityConfig.java
```

В `SecurityConfig` настраивается:

- отключение CSRF;
- отключение стандартной формы логина;
- stateless-сессии;
- открытый доступ к `/auth/signup` и `/auth/login`;
- защита всех остальных endpoint-ов;
- подключение собственного `AuthFilter`.

---

## Как устроена игровая логика

### Состояние игры

Игра хранится в объекте `DomainGame`. В нём есть:

- `uuid` — уникальный идентификатор игры;
- `board` — игровое поле;
- `mode` — режим игры;
- `firstPlayerUuid` — UUID первого игрока;
- `secondPlayerUuid` — UUID второго игрока;
- `firstPlayerMark` — знак первого игрока;
- `secondPlayerMark` — знак второго игрока;
- `state` — текущее состояние игры.

### Режимы игры

```java
public enum GameMode {
    VS_COMPUTER,
    VS_USER
}
```

`VS_COMPUTER` — пользователь играет против компьютера.

`VS_USER` — один пользователь создаёт игру, второй пользователь подключается через `/join`.

### Состояния игры

```java
public enum GameStateType {
    WAITING_FOR_PLAYERS,
    PLAYER_TURN,
    DRAW,
    PLAYER_WIN
}
```

- `WAITING_FOR_PLAYERS` — игра создана, но второй игрок ещё не подключился;
- `PLAYER_TURN` — сейчас ход конкретного пользователя;
- `DRAW` — игра закончилась ничьей;
- `PLAYER_WIN` — игра закончилась победой пользователя.

### Проверка победителя

Победа проверяется в `GameRules`. Сервер проверяет:

- все строки;
- все столбцы;
- две диагонали;
- наличие свободных клеток для определения ничьей.

Если сумма линии равна `3`, победил игрок с `CROSS`. Если сумма линии равна `-3`, победил игрок с `ZERO`.

### Валидация ходов

Сервер проверяет, что:

- игра существует;
- пользователь авторизован;
- пользователь является участником игры;
- сейчас действительно его ход;
- изменена ровно одна клетка;
- нельзя менять уже занятые клетки;
- нельзя менять предыдущие ходы;
- нельзя поставить чужой знак;
- значения на поле могут быть только `0`, `1`, `-1`;
- нельзя сделать ход после завершения игры.

### Игра против компьютера

В режиме `VS_COMPUTER` пользователь играет за `CROSS`, а компьютер — за `ZERO`.

После хода пользователя сервер:

1. Проверяет корректность хода.
2. Проверяет, не победил ли пользователь.
3. Если игра не закончена, автоматически делает ход компьютера.
4. Проверяет, не победил ли компьютер.
5. Сохраняет обновлённое состояние игры в PostgreSQL.

Для хода компьютера используется алгоритм **minimax**. Он перебирает возможные варианты ходов и выбирает оптимальный ход для компьютера.

### Игра между двумя пользователями

В режиме `VS_USER` первый пользователь создаёт игру, а второй подключается к ней через endpoint:

```http
POST /game/{uuid}/join
```

До подключения второго игрока игра находится в состоянии:

```text
WAITING_FOR_PLAYERS
```

После подключения второго игрока игра переходит в состояние:

```text
PLAYER_TURN
```

Далее сервер контролирует очередность ходов. Первый игрок ставит `1`, второй игрок ставит `-1`. Если пользователь пытается сходить два раза подряд, сервер возвращает ошибку.

---

## REST API

Базовый адрес приложения:

```text
http://localhost:8080
```

### Регистрация пользователя

```http
POST /auth/signup
```

Пример запроса:

```bash
curl -X POST http://localhost:8080/auth/signup \
  -H "Content-Type: application/json" \
  -d '{
    "login": "sergey",
    "password": "12345"
  }'
```

Пример ответа:

```json
{
  "success": true
}
```

Если пользователь уже существует:

```json
{
  "message": "User already exists"
}
```

---

### Авторизация пользователя

```http
POST /auth/login
```

Пример запроса:

```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Authorization: Basic c2VyZ2V5OjEyMzQ1"
```

Пример ответа:

```json
{
  "uuid": "d6b13779-5d2f-4ac1-8285-a3ce8785ee3a"
}
```

---

### Создание игры против компьютера

```http
POST /game?mode=VS_COMPUTER
```

Пример запроса:

```bash
curl -X POST "http://localhost:8080/game?mode=VS_COMPUTER" \
  -H "Authorization: Basic c2VyZ2V5OjEyMzQ1"
```

Пример ответа:

```json
{
  "uuid": "674a2e46-346c-4338-943f-723f95273235",
  "board": {
    "cells": [[0,0,0],[0,0,0],[0,0,0]]
  },
  "mode": "VS_COMPUTER",
  "firstPlayerUuid": "d6b13779-5d2f-4ac1-8285-a3ce8785ee3a",
  "secondPlayerUuid": null,
  "firstPlayerMark": "CROSS",
  "secondPlayerMark": "ZERO",
  "stateType": "PLAYER_TURN",
  "stateUserUuid": "d6b13779-5d2f-4ac1-8285-a3ce8785ee3a"
}
```

---

### Создание игры между пользователями

```http
POST /game?mode=VS_USER
```

Пример запроса:

```bash
curl -X POST "http://localhost:8080/game?mode=VS_USER" \
  -H "Authorization: Basic c2VyZ2V5OjEyMzQ1"
```

В этом режиме игра сначала создаётся в состоянии ожидания второго игрока:

```text
WAITING_FOR_PLAYERS
```

---

### Получение списка доступных игр

```http
GET /game/available
```

Пример запроса:

```bash
curl -X GET "http://localhost:8080/game/available" \
  -H "Authorization: Basic c2VyZ2V5OjEyMzQ1"
```

Этот endpoint возвращает игры в режиме `VS_USER`, к которым ещё не подключился второй игрок.

---

### Подключение второго игрока

```http
POST /game/{uuid}/join
```

Пример запроса:

```bash
curl -X POST "http://localhost:8080/game/e746b6d1-280e-4f0d-9c37-73c3d19083ad/join" \
  -H "Authorization: Basic YWxleDoxMjM="
```

После подключения второго игрока игра переходит в активное состояние, и право хода принадлежит первому игроку.

---

### Получение игры по UUID

```http
GET /game/{uuid}
```

Пример запроса:

```bash
curl -X GET "http://localhost:8080/game/674a2e46-346c-4338-943f-723f95273235" \
  -H "Authorization: Basic c2VyZ2V5OjEyMzQ1"
```

---

### Выполнение хода

```http
POST /game/{uuid}
```

При ходе клиент отправляет новое состояние поля. Сервер сравнивает старое состояние игры из базы данных с новым состоянием из запроса и проверяет, что был сделан только один корректный ход.

Пример хода в игре против компьютера:

```bash
curl -X POST "http://localhost:8080/game/674a2e46-346c-4338-943f-723f95273235" \
  -H "Authorization: Basic c2VyZ2V5OjEyMzQ1" \
  -H "Content-Type: application/json" \
  -d '{
    "uuid": "674a2e46-346c-4338-943f-723f95273235",
    "board": {
      "cells": [[1,0,0],[0,0,0],[0,0,0]]
    },
    "mode": "VS_COMPUTER",
    "firstPlayerUuid": "d6b13779-5d2f-4ac1-8285-a3ce8785ee3a",
    "secondPlayerUuid": null,
    "firstPlayerMark": "CROSS",
    "secondPlayerMark": "ZERO",
    "stateType": "PLAYER_TURN",
    "stateUserUuid": "d6b13779-5d2f-4ac1-8285-a3ce8785ee3a"
  }'
```

После хода пользователя в режиме `VS_COMPUTER` сервер автоматически добавит ход компьютера и вернёт обновлённое поле.

---

### Получение пользователя по UUID

```http
GET /user/{uuid}
```

Пример запроса:

```bash
curl -X GET "http://localhost:8080/user/d6b13779-5d2f-4ac1-8285-a3ce8785ee3a" \
  -H "Authorization: Basic c2VyZ2V5OjEyMzQ1"
```

Пример ответа:

```json
{
  "uuid": "d6b13779-5d2f-4ac1-8285-a3ce8785ee3a",
  "login": "sergey"
}
```

---

## Пример ошибки

Если обратиться к защищённому endpoint-у без авторизации:

```bash
curl -i -X POST "http://localhost:8080/game?mode=VS_COMPUTER"
```

Сервер вернёт:

```text
HTTP/1.1 401
```

Если пользователь делает некорректный ход, например пытается сходить не в свою очередь, сервер вернёт ошибку с описанием причины:

```json
{
  "timestamp": "2026-04-28T10:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Not your turn"
}
```

---

## Структура проекта

```text
TicTacToeT04B
├── build.gradle.kts
├── settings.gradle.kts
├── gradlew
├── gradlew.bat
├── readme.md
└── src
    └── main
        ├── java
        │   ├── app
        │   │   └── TicTacToeApplication.java
        │   ├── di
        │   │   └── SecurityConfig.java
        │   ├── domain
        │   │   ├── exception
        │   │   ├── model
        │   │   └── service
        │   ├── datasource
        │   │   ├── converter
        │   │   ├── mapper
        │   │   ├── model
        │   │   ├── repository
        │   │   └── service
        │   └── web
        │       ├── controller
        │       ├── error
        │       ├── filter
        │       ├── mapper
        │       └── model
        └── resources
            └── application.properties
```

---

## Настройка базы данных

Проект использует PostgreSQL.

В файле:

```text
src/main/resources/application.properties
```

указаны настройки подключения:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/tictactoe
spring.datasource.username=sergey_sahinov
spring.datasource.password=

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
```

Перед запуском нужно создать базу данных:

```sql
CREATE DATABASE tictactoe;
```

Если у вас другой пользователь PostgreSQL или пароль, нужно изменить:

```properties
spring.datasource.username=your_username
spring.datasource.password=your_password
```

---

## Запуск проекта

### 1. Клонировать репозиторий

```bash
git clone <repository-url>
cd <repository-folder>/src/TicTacToeT04B
```

Если проект лежит сразу в корне репозитория, перейдите в папку, где находится файл `build.gradle.kts`.

---

### 2. Проверить Java

Для запуска нужна Java 21.

```bash
java -version
```

---

### 3. Создать базу данных PostgreSQL

Зайдите в PostgreSQL:

```bash
psql postgres
```

Создайте базу:

```sql
CREATE DATABASE tictactoe;
```

Выйдите из psql:

```sql
\q
```

---

### 4. Настроить `application.properties`

Откройте файл:

```text
src/main/resources/application.properties
```

Укажите свои данные PostgreSQL:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/tictactoe
spring.datasource.username=your_username
spring.datasource.password=your_password
```

---

### 5. Запустить приложение

Linux/macOS:

```bash
./gradlew bootRun
```

Windows:

```bash
gradlew.bat bootRun
```

После успешного запуска приложение будет доступно по адресу:

```text
http://localhost:8080
```

---

## Быстрая проверка через demo_test.py

В проекте есть готовый демонстрационный сценарий:

```text
demo_test.py
```

Он автоматически выполняет основные запросы:

1. Проверяет, что без авторизации `/game` возвращает `401`.
2. Регистрирует двух пользователей.
3. Авторизует пользователей.
4. Создаёт игру против компьютера.
5. Делает ход против компьютера.
6. Создаёт игру между двумя пользователями.
7. Показывает список доступных игр.
8. Подключает второго игрока.
9. Проверяет очередность ходов.
10. Проверяет ошибку при попытке сходить два раза подряд.
11. Проводит победный сценарий.
12. Получает пользователя по UUID.

Запуск:

```bash
python3 demo_test.py
```

Перед запуском скрипта приложение должно быть уже запущено через:

```bash
./gradlew bootRun
```

---

## Ручная проверка API

### 1. Проверить защиту endpoint-ов

```bash
curl -i -X POST "http://localhost:8080/game?mode=VS_COMPUTER"
```

Ожидаемый результат:

```text
HTTP/1.1 401
```

---

### 2. Зарегистрировать пользователей

```bash
curl -X POST http://localhost:8080/auth/signup \
  -H "Content-Type: application/json" \
  -d '{"login":"sergey","password":"12345"}'
```

```bash
curl -X POST http://localhost:8080/auth/signup \
  -H "Content-Type: application/json" \
  -d '{"login":"alex","password":"123"}'
```

---

### 3. Авторизоваться

```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Authorization: Basic c2VyZ2V5OjEyMzQ1"
```

```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Authorization: Basic YWxleDoxMjM="
```

---

### 4. Создать игру против компьютера

```bash
curl -X POST "http://localhost:8080/game?mode=VS_COMPUTER" \
  -H "Authorization: Basic c2VyZ2V5OjEyMzQ1"
```

---

### 5. Создать игру между пользователями

```bash
curl -X POST "http://localhost:8080/game?mode=VS_USER" \
  -H "Authorization: Basic c2VyZ2V5OjEyMzQ1"
```

---

### 6. Посмотреть доступные игры

```bash
curl -X GET "http://localhost:8080/game/available" \
  -H "Authorization: Basic c2VyZ2V5OjEyMzQ1"
```

---

### 7. Подключить второго игрока

```bash
curl -X POST "http://localhost:8080/game/<game_uuid>/join" \
  -H "Authorization: Basic YWxleDoxMjM="
```

---

### 8. Получить игру

```bash
curl -X GET "http://localhost:8080/game/<game_uuid>" \
  -H "Authorization: Basic c2VyZ2V5OjEyMzQ1"
```

---

### 9. Сделать ход

```bash
curl -X POST "http://localhost:8080/game/<game_uuid>" \
  -H "Authorization: Basic c2VyZ2V5OjEyMzQ1" \
  -H "Content-Type: application/json" \
  -d '{
    "uuid":"<game_uuid>",
    "board":{"cells":[[1,0,0],[0,0,0],[0,0,0]]},
    "mode":"VS_USER",
    "firstPlayerUuid":"<first_player_uuid>",
    "secondPlayerUuid":"<second_player_uuid>",
    "firstPlayerMark":"CROSS",
    "secondPlayerMark":"ZERO",
    "stateType":"PLAYER_TURN",
    "stateUserUuid":"<first_player_uuid>"
  }'
```

---

## Проверка данных в PostgreSQL

Подключиться к базе:

```bash
psql tictactoe
```

Посмотреть таблицы:

```sql
\dt
```

Посмотреть пользователей:

```sql
SELECT * FROM users;
```

Посмотреть игры:

```sql
SELECT uuid, mode, first_player_uuid, second_player_uuid, state_type, state_user_uuid, cells
FROM games;
```

Посмотреть конкретную игру:

```sql
SELECT uuid, mode, state_type, state_user_uuid, cells
FROM games
WHERE uuid = '<game_uuid>';
```

---

## Что показывает этот проект

Этот проект демонстрирует навыки backend-разработки:

- проектирование REST API;
- работа с Java и Spring Boot;
- разделение приложения на слои;
- реализация бизнес-логики;
- работа с PostgreSQL;
- использование JPA и Hibernate;
- настройка Spring Security;
- реализация собственной авторизации через фильтр;
- работа с UUID;
- обработка ошибок;
- валидация входных данных;
- сохранение состояния приложения в базе данных;
- написание демонстрационного сценария для проверки API.

Главная ценность проекта в том, что это не консольная игра, а backend-сервис с базой данных, авторизацией, REST API и несколькими сценариями работы.

---

## Возможные улучшения

В будущем проект можно расширить:

- добавить хеширование паролей через BCrypt;
- заменить Basic Auth на JWT;
- добавить unit-тесты для `GameRules` и `GameServiceImpl`;
- добавить integration-тесты для REST API;
- добавить Swagger/OpenAPI-документацию;
- добавить Docker Compose для запуска приложения вместе с PostgreSQL;
- добавить frontend;
- добавить WebSocket для обновления игры в реальном времени;
- добавить историю игр пользователя;
- добавить рейтинг игроков.

---

## Краткий итог

**Tic-Tac-Toe Backend** — это Java/Spring Boot backend для игры в крестики-нолики с авторизацией, PostgreSQL, JPA, REST API, режимом игры против компьютера и режимом игры между двумя пользователями. Проект показывает полный цикл работы backend-приложения: от HTTP-запроса и проверки безопасности до бизнес-логики, сохранения состояния в базе данных и возврата результата клиенту.

