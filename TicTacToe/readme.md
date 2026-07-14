# Tic-Tac-Toe Backend

Backend-приложение для игры в крестики-нолики на **Java 21** с использованием **Spring Boot 3**, **Spring Web**, **Spring Data JPA**, **Spring Security**, **JWT**, **Hibernate** и **PostgreSQL**.

Проект представляет собой полноценный REST-сервис: поддерживает регистрацию и авторизацию пользователей, выдачу и обновление JWT-токенов, игру против компьютера и другого пользователя, хранение партий, историю завершённых игр и таблицу лидеров.

---

## Возможности

### Пользователи и безопасность

- регистрация пользователей;
- ролевая модель с ролью `USER`;
- хранение ролей пользователя;
- JWT-аутентификация вместо Basic Auth;
- генерация `accessToken` и `refreshToken`;
- раздельная подпись access- и refresh-токенов;
- хранение UUID и ролей в claims access-токена;
- валидация access- и refresh-токенов;
- обновление access-токена по refresh-токену;
- обновление пары access/refresh токенов;
- получение текущего пользователя по access-токену;
- собственная реализация `JwtAuthentication`;
- установка авторизации через `SecurityContextHolder`;
- stateless-конфигурация Spring Security;
- собственный фильтр `AuthFilter`.

### Игровая логика

- режим `VS_COMPUTER`;
- режим `VS_USER`;
- список игр, ожидающих второго игрока;
- подключение второго пользователя;
- контроль очередности ходов;
- запрет изменения занятых клеток и предыдущих ходов;
- проверка победы по строкам, столбцам и диагоналям;
- определение ничьей;
- запрет ходов после завершения партии;
- автоматический ход компьютера;
- сохранение состояния игры в PostgreSQL;
- сохранение даты и времени создания игры.

### История и рейтинг

- получение завершённых игр текущего пользователя по access-токену;
- в историю входят победы пользователя и ничьи;
- поражения не включаются в историю согласно ТЗ;
- сортировка истории по дате создания;
- расчёт коэффициента побед;
- сортировка пользователей по коэффициенту побед;
- получение первых `N` игроков таблицы лидеров;
- возврат UUID, логина и коэффициента побед.

---

## Технологии

- Java 21
- Spring Boot 3
- Spring Web
- Spring Security
- JWT (`io.jsonwebtoken`)
- Spring Data JPA
- Hibernate
- PostgreSQL
- Gradle Kotlin DSL
- Jackson
- REST API

---

## Архитектура

```text
src/main/java
├── app
├── di
├── domain
├── datasource
└── web
```

### `app`

Точка входа в Spring Boot-приложение:

```text
TicTacToeApplication.java
```

### `web`

HTTP-слой:

- REST-контроллеры;
- web-модели;
- JWT-фильтр;
- обработчик ошибок;
- мапперы между web- и domain-моделями.

Основные классы:

```text
web/controller/AuthController.java
web/controller/GameController.java
web/controller/UserController.java
web/filter/AuthFilter.java
web/error/GlobalExceptionHandler.java
web/mapper/WebDomainMapper.java
web/model/JwtRequest.java
web/model/JwtResponse.java
web/model/RefreshJwtRequest.java
web/model/UserInfoResponse.java
web/model/WebGame.java
web/model/WebBoard.java
```

### `domain`

Бизнес-модели и сервисные интерфейсы:

```text
DomainGame
DomainBoard
DomainUser
Role
JwtAuthentication
LeaderInfo
GameMode
GameState
GameStateType
PlayerMark
GameService
UserService
AuthService
JwtProvider
JwtUtil
```

### `datasource`

Слой PostgreSQL/JPA:

```text
datasource/model/DsGame.java
datasource/model/DsUser.java
datasource/model/DsBoard.java
datasource/repository/GameRepository.java
datasource/repository/UserRepository.java
datasource/service/GameServiceImpl.java
datasource/service/UserServiceImpl.java
datasource/mapper/DomainDsMapper.java
datasource/mapper/UserDsMapper.java
datasource/converter/BoardCellsConverter.java
```

### `di`

Конфигурация безопасности:

```text
di/SecurityConfig.java
```

---

## JWT-аутентификация

Пользователь отправляет логин и пароль:

```http
POST /auth/login
Content-Type: application/json
```

```json
{
  "login": "sergey",
  "password": "12345"
}
```

Сервер возвращает:

```json
{
  "type": "Bearer",
  "accessToken": "<access-token>",
  "refreshToken": "<refresh-token>"
}
```

Для защищённых endpoint’ов используется заголовок:

```http
Authorization: Bearer <accessToken>
```

### Обработка запроса

1. `AuthFilter` получает заголовок `Authorization`.
2. Извлекает токен после `Bearer `.
3. `JwtProvider` валидирует токен.
4. `JwtProvider` получает claims.
5. `JwtUtil` создаёт `JwtAuthentication`.
6. Авторизация сохраняется в `SecurityContextHolder`.
7. Запрос передаётся дальше по цепочке фильтров.

`AuthFilter` наследуется от `OncePerRequestFilter`, поэтому JWT-логика находится в `doFilterInternal()` и выполняется один раз на запрос.

---

## Игровая модель

Игровое поле — матрица `3 × 3`:

```text
0  = пустая клетка
1  = CROSS
-1 = ZERO
```

Игра содержит:

- `uuid`;
- `board`;
- `mode`;
- `firstPlayerUuid`;
- `secondPlayerUuid`;
- `firstPlayerMark`;
- `secondPlayerMark`;
- `state`;
- `createdAt`.

Режимы:

```java
public enum GameMode {
    VS_COMPUTER,
    VS_USER
}
```

Состояния:

```java
public enum GameStateType {
    WAITING_FOR_PLAYERS,
    PLAYER_TURN,
    DRAW,
    PLAYER_WIN
}
```

---

## Игра против компьютера

В режиме `VS_COMPUTER` пользователь играет за `CROSS`, компьютер — за `ZERO`.

После хода пользователя сервер:

1. проверяет корректность изменения поля;
2. проверяет победу или ничью;
3. выполняет ход компьютера;
4. повторно проверяет состояние;
5. сохраняет игру в PostgreSQL.

Для выбора хода компьютера используется алгоритм **minimax**.

---

## Игра между пользователями

В режиме `VS_USER`:

1. первый пользователь создаёт игру;
2. игра получает состояние `WAITING_FOR_PLAYERS`;
3. второй авторизованный пользователь подключается через `/game/{uuid}/join`;
4. игра переходит в `PLAYER_TURN`;
5. сервер проверяет JWT и очередность ходов;
6. после каждого хода обновлённое состояние сохраняется в базе.

Дата создания не изменяется при подключении второго игрока и последующих ходах.

---

## История игр

Endpoint истории получает UUID пользователя из access-токена.

В результат включаются:

- `DRAW`, если пользователь участвовал в игре;
- `PLAYER_WIN`, если `stateUserUuid` совпадает с UUID пользователя.

Результат сортируется по `createdAt` от новых игр к старым.

---

## Таблица лидеров

Для каждого пользователя рассчитывается:

```text
количество побед / количество завершённых игр
```

В завершённые игры входят победы, поражения и ничьи. Результаты сортируются по убыванию, после чего выбираются первые `N` записей.

---

## REST API

Базовый адрес:

```text
http://localhost:8080
```

### Публичные endpoint’ы

```text
POST /auth/signup
POST /auth/login
POST /auth/access
```

### Защищённые endpoint’ы

```text
POST /auth/refresh
GET  /auth/me

POST /game?mode=VS_COMPUTER
POST /game?mode=VS_USER
GET  /game/available
POST /game/{uuid}/join
GET  /game/{uuid}
POST /game/{uuid}
GET  /game/history
GET  /game/leaders?limit=N

GET  /user/{uuid}
```

---

## Примеры запросов

### Регистрация

```bash
curl -X POST http://localhost:8080/auth/signup \
  -H "Content-Type: application/json" \
  -d '{"login":"sergey","password":"12345"}'
```

### Авторизация

```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"login":"sergey","password":"12345"}'
```

### Текущий пользователь

```bash
curl http://localhost:8080/auth/me \
  -H "Authorization: Bearer <access-token>"
```

### Обновление access-токена

```bash
curl -X POST http://localhost:8080/auth/access \
  -H "Content-Type: application/json" \
  -d '{"refreshToken":"<refresh-token>"}'
```

### Создание игры против компьютера

```bash
curl -X POST "http://localhost:8080/game?mode=VS_COMPUTER" \
  -H "Authorization: Bearer <access-token>"
```

### Создание игры между пользователями

```bash
curl -X POST "http://localhost:8080/game?mode=VS_USER" \
  -H "Authorization: Bearer <access-token>"
```

### Подключение второго игрока

```bash
curl -X POST "http://localhost:8080/game/<game-uuid>/join" \
  -H "Authorization: Bearer <second-player-access-token>"
```

### Выполнение хода

```bash
curl -X POST "http://localhost:8080/game/<game-uuid>" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <access-token>" \
  -d '{
    "uuid":"<game-uuid>",
    "board":{
      "cells":[
        [1,0,0],
        [0,0,0],
        [0,0,0]
      ]
    }
  }'
```

### История

```bash
curl http://localhost:8080/game/history \
  -H "Authorization: Bearer <access-token>"
```

### Таблица лидеров

```bash
curl "http://localhost:8080/game/leaders?limit=10" \
  -H "Authorization: Bearer <access-token>"
```

---

## Настройка PostgreSQL

Пример `application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/tictactoe
spring.datasource.username=your_username
spring.datasource.password=your_password

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
```

Создание базы:

```sql
CREATE DATABASE tictactoe;
```

Проверка данных:

```sql
SELECT * FROM users;
```

```sql
SELECT
    uuid,
    mode,
    first_player_uuid,
    second_player_uuid,
    state_type,
    state_user_uuid,
    created_at,
    cells
FROM games;
```

---

## Запуск

```bash
git clone <repository-url>
cd <repository-folder>
```

Проверить Java:

```bash
java -version
```

Создать базу PostgreSQL и настроить `application.properties`.

Запуск на macOS/Linux:

```bash
./gradlew bootRun
```

Запуск на Windows:

```bash
gradlew.bat bootRun
```

После запуска API доступно по адресу:

```text
http://localhost:8080
```

---

## Что демонстрирует проект

- проектирование REST API;
- многослойную архитектуру;
- Java и Spring Boot;
- Spring Security;
- JWT access/refresh tokens;
- роли и `GrantedAuthority`;
- `SecurityContextHolder`;
- PostgreSQL, JPA и Hibernate;
- JPQL-запросы;
- бизнес-логику игры;
- алгоритм minimax;
- валидацию пользовательских действий;
- работу с UUID;
- историю и рейтинг пользователей;
- обработку ошибок.

---

## Возможные улучшения

- BCrypt для хеширования паролей;
- хранение JWT-секретов в переменных окружения;
- Swagger/OpenAPI;
- unit- и integration-тесты;
- Docker Compose;
- Liquibase или Flyway;
- WebSocket для обновления игры в реальном времени;
- пагинация истории;
- отзыв refresh-токенов.

---

## Итог

**Tic-Tac-Toe Backend** — Java/Spring Boot-сервис с JWT-аутентификацией, PostgreSQL, двумя игровыми режимами, историей завершённых игр и таблицей лидеров.

Проект демонстрирует полный цикл backend-разработки: от HTTP-запроса и проверки токена до выполнения бизнес-логики, сохранения данных в PostgreSQL и возврата результата клиенту.
