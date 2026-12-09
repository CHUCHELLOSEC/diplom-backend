# ФИНАЛЬНЫЙ КОМПЛЕКТ — с чего начать

Всё, что нужно для сдачи диплома, лежит в этой папке. Ниже — что где находится и
что делать по шагам.

## 1. Что внутри

```
ads-diploma-FINAL/
├── README.md                     — описание проекта, API, запуск, решения
├── pom.xml                       — Maven-проект (Spring Boot 4.1.2)
├── mvnw / mvnw.cmd               — Maven Wrapper (сборка без установки Maven)
├── src/                          — весь код backend (60 Java-файлов)
│   ├── main/java/ru/skypro/homework/
│   │   ├── controller/           — 19 REST-эндпоинтов
│   │   ├── dto/                  — DTO по openapi.yaml (+@Schema, валидация)
│   │   ├── entity/               — User, Ad, Comment
│   │   ├── repository/           — Spring Data JPA
│   │   ├── mapper/               — MapStruct (Entity ↔ DTO)
│   │   ├── service/              — бизнес-логика, права USER/ADMIN
│   │   ├── security/             — HTTP Basic, 401/403, проверка прав
│   │   ├── storage/              — картинки в файловой системе
│   │   ├── config/               — Security, OpenAPI, создание администратора
│   │   └── exception/            — обработка ошибок
│   ├── main/resources/           — application.properties + Liquibase-миграции
│   └── test/java/                — 54 теста
├── run/
│   ├── ads-backend.jar           — готовое приложение (запускается без IDEA)
│   └── start.bat                 — запуск jar двойным кликом
└── docs/
    ├── Пояснительная записка.docx — дипломная записка (20 страниц)
    ├── PLAN.md                   — план по 4 этапам + чек-лист критериев
    ├── DEFENSE.md                — шпаргалка к защите (5 минут + вопросы)
    ├── VERIFICATION.md           — отчёт о сквозной проверке проекта
    ├── FINAL.md                  — этот файл
    └── make_diploma_docx.py      — скрипт пересборки записки (не обязателен)
```

## 2. Запуск за 3 шага

1. **Создать базу данных** (PostgreSQL должен быть запущен):

   ```bash
   psql -U postgres -c "CREATE DATABASE ads;"
   ```

   Пароль по умолчанию — `Postgres`. Если другой: поменять в
   `src/main/resources/application.properties` (`spring.datasource.password`) или
   задать переменную окружения `DB_PASSWORD`.

2. **Запустить приложение** — любой из вариантов:
   - открыть папку в IntelliJ IDEA и запустить `AdsApplication`;
   - `mvnw.cmd spring-boot:run` в корне проекта;
   - `run\start.bat` (готовый jar, ничего собирать не нужно).

3. **Проверить**: Swagger UI — <http://localhost:8080/swagger-ui.html>.
   Администратор: `admin@skypro.ru` / `admin12345`.
   Фронтенд:
   `docker run -p 3000:3000 --rm ghcr.io/dmitry-bizin/front-react-avito:v1.21`
   → <http://localhost:3000>.

## 3. Проверка перед сдачей

- тесты: `mvnw.cmd test` → ожидается **54 теста, BUILD SUCCESS**;
- сборка: `mvnw.cmd package` → `target/ads-0.0.1-SNAPSHOT.jar`;
- в БД должны появиться таблицы `users`, `ads`, `comments` (создаются Liquibase);
- сквозная проверка уже выполнена: см. `docs/VERIFICATION.md`
  (PostgreSQL 18 + все HTTP-сценарии: 201/200/204/400/401/403/404).

## 4. Что отправить наставнику

- ссылку на PR в своём форке репозитория (код проекта);
- скринкаст демонстрации (4-я неделя);
- пояснительную записку `docs/Пояснительная записка.docx`
  (перед сдачей вписать ФИО и группу на титульном листе);
- при желании — отчёт `docs/VERIFICATION.md` как доказательство работоспособности.

## 5. План сдачи по неделям

Используй `docs/PLAN.md`: там расписано, что относится к каждому этапу
(DTO/контроллеры → БД/мапперы → сервисы/безопасность → картинки/тесты/демо),
какие файлы показывать на каждом этапе и чек-лист всех критериев оценки.

## 6. Защита

`docs/DEFENSE.md` — тайминг выступления на 5 минут, демо-сценарий по шагам,
объяснение архитектурных решений и 15 вероятных вопросов с короткими ответами.

## 7. Если что-то не запускается

| Симптом | Причина / решение |
|---|---|
| `Connection refused` к `localhost:5432` | не запущен PostgreSQL |
| `database "ads" does not exist` | выполнить `CREATE DATABASE ads;` |
| `password authentication failed` | исправить пароль в `application.properties` |
| `Port 8080 was already in use` | освободить порт или задать `server.port` |
| IDEA не видит зависимости | открыть папку проекта, `Reload All Maven Projects`, SDK = JDK 27 |

Подробнее — в `README.md` и `docs/VERIFICATION.md`.
