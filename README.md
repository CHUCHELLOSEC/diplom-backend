# Площадка по перепродаже вещей — backend

Серверная часть площадки объявлений (аналог Avito), написанная на Java/Spring Boot.
Проект выполнен как дипломная работа по программе «Java-разработчик» и полностью
совместим с готовым фронтендом из технического задания.

## Что умеет приложение

- регистрация и авторизация пользователей (HTTP Basic, пароли хранятся в виде BCrypt-хешей);
- роли `USER` и `ADMIN`: администратор может редактировать и удалять любые объявления и
  комментарии, пользователь — только свои;
- CRUD объявлений: создание (multipart с картинкой), список всех объявлений, объявления
  текущего пользователя, подробная карточка, обновление, удаление;
- комментарии к объявлениям: добавление, список, редактирование и удаление своих
  комментариев (администратор — любых);
- загрузка и отдача картинок объявлений и аватарок пользователей;
- профиль пользователя: просмотр, изменение имени/фамилии/телефона, смена пароля, аватар;
- документация API в Swagger UI;
- миграции схемы БД (Liquibase) и автоматические тесты (интеграционные + unit).

## Стек

| Технология | Версия | Назначение |
|---|---|---|
| Java | 17 (собирается и запускается на JDK 27) | язык |
| Spring Boot | 4.1.2 | основа приложения, автоконфигурация |
| Spring MVC | 7.0.x | REST-контроллеры, multipart |
| Spring Data JPA / Hibernate | 7.0.x | доступ к данным |
| Spring Security | 7.0.x | HTTP Basic, роли, BCrypt |
| PostgreSQL | 14+ | основная СУБД |
| Liquibase | 4.x | миграции схемы |
| MapStruct | 1.6.3 | маппинг Entity ↔ DTO |
| Lombok | из Spring Boot BOM | геттеры/сеттеры/конструкторы |
| springdoc-openapi | 3.1.1 | Swagger UI, OpenAPI 3 |
| JUnit 6, MockMvc, AssertJ | из Spring Boot BOM | тесты |
| H2 | из Spring Boot BOM | БД для тестов |

## Структура проекта

```
src/main/java/ru/skypro/homework
├── AdsApplication.java          точка входа
├── config/                      Spring Security, OpenAPI, создание администратора
├── controller/                  Auth, User, Ad, Comment, Image — REST-эндпоинты
├── dto/                         DTO по спецификации OpenAPI (+ @Schema, валидация)
├── entity/                      UserEntity, AdEntity, CommentEntity, Role
├── exception/                   доменные исключения и единый обработчик ошибок
├── mapper/                      MapStruct-мапперы Entity ↔ DTO
├── repository/                  Spring Data JPA репозитории
├── security/                    UserDetailsService, 401/403-обработчики, проверка прав
├── service/ + service/impl      бизнес-логика
├── storage/                     хранение картинок в файловой системе
└── util/                        ссылки на картинки, формирование ответа с изображением
src/main/resources
├── application.properties       настройки БД, картинок, администратора
└── db/changelog                 Liquibase-миграции
src/test/java/ru/skypro/homework тесты (интеграционные и unit)
```

## Быстрый старт

### 1. Требования

- JDK 27 (или JDK 17+; в проекте задан `java.version=17`);
- PostgreSQL 14+ (локально или в Docker);
- Maven (или Maven Wrapper `mvnw.cmd`, лежащий в проекте);
- Docker Desktop — только для запуска фронтенда.

### 2. Создать базу данных

```sql
-- выполнить от имени пользователя postgres
CREATE DATABASE ads;
```

Через `psql`:

```bash
psql -U postgres -c "CREATE DATABASE ads;"
```

Или через pgAdmin/DataGrip: правый клик по Databases → Create → Database → имя `ads`.

Параметры подключения по умолчанию — `jdbc:postgresql://localhost:5432/ads`,
пользователь `postgres`, пароль `Postgres`. Их можно изменить в
`src/main/resources/application.properties` или переопределить переменными окружения
`DB_URL`, `DB_USERNAME`, `DB_PASSWORD` (например, в Run Configuration в IDEA).

Схема БД создаётся автоматически миграциями Liquibase при первом запуске —
вручную создавать таблицы не нужно.

### 3. Запустить приложение

В IntelliJ IDEA:

1. `File → Open` → выбрать папку проекта (или `pom.xml`);
2. дождаться загрузки Maven-зависимостей и индексации;
3. открыть `AdsApplication` и нажать `Run`.

Через командную строку (из папки проекта):

```bash
mvnw.cmd spring-boot:run
```

или, если Maven установлен глобально:

```bash
mvn spring-boot:run
```

Приложение поднимется на `http://localhost:8080`.

### 4. Проверить работу

- Swagger UI — <http://localhost:8080/swagger-ui.html>
- OpenAPI-спецификация — <http://localhost:8080/v3/api-docs>
- Администратор создаётся при первом запуске автоматически:
  - логин: `admin@skypro.ru`
  - пароль: `admin12345`

логин/пароль администратора задаются в `application.properties`
(`app.admin.*`) и легко меняются.

### 5. Запустить фронтенд

```bash
docker run -p 3000:3000 --rm ghcr.io/dmitry-bizin/front-react-avito:v1.21
```

Открыть <http://localhost:3000>, зарегистрироваться или войти существующим пользователем.
Фронтенд обращается к backend по адресу `http://localhost:8080`, поэтому приложение
должно быть уже запущено.

### 6. Запустить тесты

```bash
mvnw.cmd test
```

Тестам не нужен PostgreSQL: используется H2 в памяти и те же Liquibase-миграции.
После успешного прогона в консоли будет `BUILD SUCCESS`.

## API

Все защищённые запросы используют HTTP Basic:

```
Authorization: Basic base64(login:password)
```

| Метод | Путь | Доступ | Описание | Успех |
|---|---|---|---|---|
| POST | `/register` | аноним | регистрация | 201 |
| POST | `/login` | аноним | проверка логина и пароля | 200 |
| GET | `/users/me` | авторизован | профиль текущего пользователя | 200 |
| PATCH | `/users/me` | авторизован | обновление имени/фамилии/телефона | 200 |
| PATCH | `/users/me/image` | авторизован | загрузка аватара (multipart, поле `image`) | 200 |
| POST | `/users/set_password` | авторизован | смена пароля (метод из спецификации) | 200 |
| PATCH | `/users/set_password` | авторизован | смена пароля (метод, который использует фронтенд) | 200 |
| GET | `/ads` | аноним | все объявления | 200 |
| POST | `/ads` | авторизован | создание объявления (multipart: `properties` + `image`) | 201 |
| GET | `/ads/me` | авторизован | объявления текущего пользователя | 200 |
| GET | `/ads/{id}` | авторизован | подробная информация об объявлении | 200 |
| PATCH | `/ads/{id}` | авторизован | обновление объявления | 200 |
| DELETE | `/ads/{id}` | авторизован | удаление объявления | 204 |
| PATCH | `/ads/{id}/image` | авторизован | обновление картинки объявления | 200 |
| GET | `/ads/{id}/comments` | авторизован | комментарии объявления | 200 |
| POST | `/ads/{id}/comments` | авторизован | добавление комментария | 200 |
| PATCH | `/ads/{adId}/comments/{commentId}` | авторизован | обновление комментария | 200 |
| DELETE | `/ads/{adId}/comments/{commentId}` | авторизован | удаление комментария | 200 |
| GET | `/ads/image/{id}` | аноним | картинка объявления | 200 |
| GET | `/users/image/{id}` | аноним | аватар пользователя | 200 |

Коды ошибок: `400` — некорректные данные, `401` — нет/неверные учётные данные,
`403` — попытка изменить чужой объект, `404` — объект не найден.
Тело ошибки: `{"message": "..."}`.

## Хранение картинок

- Сами файлы лежат в файловой системе в папке из `app.images.dir` (по умолчанию `images`
  в рабочей директории приложения). В БД хранится только имя файла — это рекомендованный
  в ТЗ способ.
- Имя файла генерируется как UUID + расширение; допускаются `jpg/jpeg/png/gif/webp`,
  MIME-тип загружаемого файла обязан начинаться с `image/`.
- В DTO поле `image` содержит часть URL (`/ads/image/{id}` или `/users/image/{id}`),
  либо `null`, если картинка не загружена. Фронтенд конкатенирует её с
  `http://localhost:8080`.
- При обновлении картинки старый файл удаляется, при удалении объявления удаляются
  и его комментарии, и файл картинки.
- Эндпоинты картинок открыты без авторизации: браузер загружает `<img>` без
  Basic-заголовка. Отдаются с `Cache-Control: no-store`, чтобы после обновления
  не показывалась старая картинка.

## Аутентификация и права

- Аутентификация — HTTP Basic, приложение stateless (сессии не используются).
- Пароли хранятся только как BCrypt-хеши (BCryptPasswordEncoder).
- Роль `ADMIN` даёт право редактировать/удалять любые объявления и комментарии.
- Роль `USER` — только свои. Чужая попытка изменения возвращает `403`.
- Публичные пути: `/login`, `/register`, `/v3/api-docs/**`, `/swagger-ui/**`,
  `GET /ads`, `GET /ads/image/**`, `GET /users/image/**`.
- CORS настроен для фронтенда на `http://localhost:3000`.

## Осознанные решения и отличия от официальной спецификации

| Ситуация | Решение |
|---|---|
| В спецификации задания `POST /users/set_password`, а фронтенд отправляет `PATCH` | Реализованы оба метода с общей логикой |
| Фронтенд запрашивает `GET /ads` без авторизации (главная страница) | `GET /ads` разрешён анонимно, остальные эндпоинты объявлений защищены |
| Фронтенд ожидает `409` при повторной регистрации, в спецификации — `400` | Возвращается `400` согласно официальной спецификации |
| Спецификация содержит поле `count` в ответах списков, фронтенд его не использует | `count` включён в ответы `Ads` и `Comments` |
| Удаление комментария: в спецификации `200`, в контракте фронтенда — `204` | Возвращается `200` с пустым телом (фронтенд проверяет только успешность) |

## Возможные проблемы и решения

| Проблема | Решение |
|---|---|
| `Connection to localhost:5432 refused` или ошибка Liquibase при старте | PostgreSQL не запущен или не создана БД `ads` — запустить сервер и выполнить `CREATE DATABASE ads;` |
| `password authentication failed for user "postgres"` | Исправить пароль в `application.properties` или задать `DB_PASSWORD` |
| `Port 8080 was already in use` | Остановить другой процесс на 8080 или задать `server.port=8081` (тогда фронтенд нужно перенастроить) |
| IDEA подчёркивает `jakarta.*` / не видит зависимости | Проект открыт не как Maven-проект: правый клик по `pom.xml` → `Add as Maven Project`, затем `Reload All Maven Projects` |
| Ошибка компиляции про Lombok/MapStruct | Убедиться, что проект собирается Maven (Build → Build Project), а не только IDE-компилятором; проверить настройки Annotation Processors |
| `AccessDeniedException` при загрузке картинки | Нет прав на запись в папку `images` — задать `app.images.dir` в другую папку или выдать права |
| Фронтенд не видит backend (CORS) | Backend должен быть запущен на 8080, фронтенд — на 3000; CORS настроен в `WebSecurityConfig` |

## Документация проекта

- [docs/FINAL.md](docs/FINAL.md) — финальный комплект: что где лежит и что сдавать;
- [docs/PLAN.md](docs/PLAN.md) — план по 4 этапам + чек-лист критериев оценки;
- [docs/DEFENSE.md](docs/DEFENSE.md) — шпаргалка к защите на 5 минут;
- [docs/VERIFICATION.md](docs/VERIFICATION.md) — отчёт о сквозной проверке;
- [docs/Пояснительная записка.docx](docs/Пояснительная%20записка.docx) — дипломная записка.

## Полезные ссылки

- [Техническое задание и шаблон проекта Skypro](https://github.com/skypro-backend/example-for-graduate-work)
- [Фронтенд-часть (React)](https://github.com/dmitry-bizin/front-react-avito)
- [Spring Boot Documentation](https://docs.spring.io/spring-boot/)
- [Spring Security Reference](https://docs.spring.io/spring-security/reference/)
- [MapStruct Documentation](https://mapstruct.org/documentation/)
- [Liquibase Documentation](https://docs.liquibase.com/)
- [springdoc-openapi](https://springdoc.org/)

## Работа в IntelliJ IDEA

Проект открывается в IntelliJ IDEA как обычный Maven-проект: достаточно выбрать папку
репозитория (`File → Open`) и дождаться импорта `pom.xml`. Project SDK — JDK 27
(в проекте задан `java.version=17`).

- **Сборка:** `Build → Build Project` или `mvnw.cmd package` в терминале.
- **Запуск:** готовая run-конфигурация `AdsApplication` (Spring Boot). Перед запуском
  создайте базу данных: `psql -U postgres -c "CREATE DATABASE ads;"`.
- **Тесты:** `mvnw.cmd test` — 54 теста (интеграционные на MockMvc + H2 и unit-тесты мапперов).
- **Swagger UI:** <http://localhost:8080/swagger-ui.html>, администратор `admin@skypro.ru` / `admin12345`.

### MCP-интеграция с агентом

В IDEA включён встроенный MCP-сервер (`Settings → AI → MCP Server`). Агент DSH
подключается к нему и может собирать проект, запускать инспекции, искать символы,
делать рефакторинги и отлаживать код — не выходя из IDE.

Этот репозиторий и данный pull request созданы из IntelliJ IDEA: коммиты и push
выполнены через встроенный терминал IDE, pull request — через её MCP-инструменты.
