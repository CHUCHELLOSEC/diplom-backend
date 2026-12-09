# -*- coding: utf-8 -*-
"""
Генерация пояснительной записки к дипломному проекту в формате .docx.
Запуск: python make_diploma_docx.py
"""
import os
from docx import Document
from docx.shared import Pt, Cm, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH, WD_BREAK
from docx.enum.section import WD_SECTION
from docx.oxml import OxmlElement
from docx.oxml.ns import qn

OUTPUT = os.path.join(
    r"C:\Users\zillapc\IdeaProjects\ads-diploma\docs",
    "Пояснительная записка.docx",
)

FONT = "Times New Roman"


def set_font(run, size=14, bold=False, italic=False):
    run.font.name = FONT
    run.font.size = Pt(size)
    run.font.bold = bold
    run.font.italic = italic
    rpr = run._element.get_or_add_rPr()
    rfonts = rpr.find(qn("w:rFonts"))
    if rfonts is None:
        rfonts = OxmlElement("w:rFonts")
        rpr.append(rfonts)
    rfonts.set(qn("w:ascii"), FONT)
    rfonts.set(qn("w:hAnsi"), FONT)
    rfonts.set(qn("w:cs"), FONT)
    rfonts.set(qn("w:eastAsia"), FONT)


def configure_styles(doc):
    normal = doc.styles["Normal"]
    normal.font.name = FONT
    normal.font.size = Pt(14)
    normal.paragraph_format.line_spacing = 1.5
    normal.paragraph_format.space_after = Pt(0)
    normal.paragraph_format.first_line_indent = Cm(1.25)
    normal.paragraph_format.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY

    for name, size in (("Heading 1", 16), ("Heading 2", 14), ("Heading 3", 14)):
        style = doc.styles[name]
        style.font.name = FONT
        style.font.size = Pt(size)
        style.font.bold = True
        style.font.color.rgb = RGBColor(0, 0, 0)
        style.paragraph_format.space_before = Pt(12)
        style.paragraph_format.space_after = Pt(6)
        style.paragraph_format.first_line_indent = Cm(0)
        style.paragraph_format.keep_with_next = True


def para(doc, text="", bold=False, italic=False, size=14, align=None,
         indent=True, space_after=0):
    p = doc.add_paragraph()
    p.paragraph_format.line_spacing = 1.5
    if not indent:
        p.paragraph_format.first_line_indent = Cm(0)
    if align is not None:
        p.paragraph_format.alignment = align
    if space_after:
        p.paragraph_format.space_after = Pt(space_after)
    if text:
        run = p.add_run(text)
        set_font(run, size=size, bold=bold, italic=italic)
    return p


def h1(doc, text):
    p = doc.add_heading(text, level=1)
    for run in p.runs:
        set_font(run, size=16, bold=True)
    return p


def h2(doc, text):
    p = doc.add_heading(text, level=2)
    for run in p.runs:
        set_font(run, size=14, bold=True)
    return p


def bullet(doc, text):
    p = doc.add_paragraph(style="List Bullet")
    p.paragraph_format.line_spacing = 1.5
    p.paragraph_format.first_line_indent = Cm(0)
    p.paragraph_format.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
    run = p.add_run(text)
    set_font(run, size=14)
    return p


def code(doc, text):
    for line in text.strip("\n").split("\n"):
        p = doc.add_paragraph()
        p.paragraph_format.first_line_indent = Cm(0)
        p.paragraph_format.line_spacing = 1.0
        p.paragraph_format.space_after = Pt(0)
        run = p.add_run(line if line else " ")
        set_font(run, size=12)
        run.font.color.rgb = RGBColor(0, 0, 0)
    doc.add_paragraph().paragraph_format.space_after = Pt(0)


def table(doc, header, rows, widths=None, font_size=12):
    t = doc.add_table(rows=1, cols=len(header))
    t.style = "Table Grid"
    t.autofit = True
    hdr = t.rows[0].cells
    for i, title in enumerate(header):
        hdr[i].text = ""
        p = hdr[i].paragraphs[0]
        p.paragraph_format.first_line_indent = Cm(0)
        p.paragraph_format.line_spacing = 1.0
        p.paragraph_format.space_after = Pt(0)
        run = p.add_run(title)
        set_font(run, size=font_size, bold=True)
        shade = OxmlElement("w:shd")
        shade.set(qn("w:val"), "clear")
        shade.set(qn("w:fill"), "D9E2F3")
        hdr[i]._tc.get_or_add_tcPr().append(shade)

    for row in rows:
        cells = t.add_row().cells
        for i, value in enumerate(row):
            cells[i].text = ""
            p = cells[i].paragraphs[0]
            p.paragraph_format.first_line_indent = Cm(0)
            p.paragraph_format.line_spacing = 1.0
            p.paragraph_format.space_after = Pt(0)
            run = p.add_run(str(value))
            set_font(run, size=font_size)

    # Шапка таблицы повторяется на каждой странице, строки не разрываются.
    for index, row in enumerate(t.rows):
        tr_pr = row._tr.get_or_add_trPr()
        cant_split = OxmlElement("w:cantSplit")
        tr_pr.append(cant_split)
        if index == 0:
            tbl_header = OxmlElement("w:tblHeader")
            tbl_header.set(qn("w:val"), "true")
            tr_pr.append(tbl_header)

    if widths:
        for row in t.rows:
            for idx, width in enumerate(widths):
                row.cells[idx].width = Cm(width)
    doc.add_paragraph().paragraph_format.space_after = Pt(0)
    return t


def page_break(doc):
    doc.add_paragraph().add_run().add_break(WD_BREAK.PAGE)


def add_page_number_footer(doc):
    section = doc.sections[0]
    paragraph = section.footer.paragraphs[0]
    paragraph.paragraph_format.first_line_indent = Cm(0)
    paragraph.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = paragraph.add_run()
    set_font(run, size=12)
    fld_begin = OxmlElement("w:fldChar")
    fld_begin.set(qn("w:fldCharType"), "begin")
    instr = OxmlElement("w:instrText")
    instr.set(qn("xml:space"), "preserve")
    instr.text = " PAGE "
    fld_end = OxmlElement("w:fldChar")
    fld_end.set(qn("w:fldCharType"), "end")
    run._r.append(fld_begin)
    run._r.append(instr)
    run._r.append(fld_end)


def build():
    doc = Document()
    section = doc.sections[0]
    section.page_width = Cm(21)
    section.page_height = Cm(29.7)
    section.left_margin = Cm(3)
    section.right_margin = Cm(1.5)
    section.top_margin = Cm(2)
    section.bottom_margin = Cm(2)
    configure_styles(doc)
    add_page_number_footer(doc)

    # ---------------------------------------------------------------- титул
    for _ in range(4):
        para(doc, "", indent=False)
    para(doc, "ДИПЛОМНЫЙ ПРОЕКТ", bold=True, size=18,
         align=WD_ALIGN_PARAGRAPH.CENTER, indent=False)
    para(doc, "", indent=False)
    para(doc, "Разработка серверной части (backend) площадки", bold=True, size=16,
         align=WD_ALIGN_PARAGRAPH.CENTER, indent=False)
    para(doc, "по перепродаже вещей", bold=True, size=16,
         align=WD_ALIGN_PARAGRAPH.CENTER, indent=False)
    para(doc, "", indent=False)
    para(doc, "Программа «Java-разработчик», финальный модуль", size=14,
         align=WD_ALIGN_PARAGRAPH.CENTER, indent=False)
    for _ in range(6):
        para(doc, "", indent=False)
    para(doc, "Выполнил: ______________________________", size=14,
         align=WD_ALIGN_PARAGRAPH.RIGHT, indent=False)
    para(doc, "Руководитель: __________________________", size=14,
         align=WD_ALIGN_PARAGRAPH.RIGHT, indent=False)
    for _ in range(5):
        para(doc, "", indent=False)
    para(doc, "2026", size=14, align=WD_ALIGN_PARAGRAPH.CENTER, indent=False)

    page_break(doc)

    # ------------------------------------------------------------ содержание
    h1(doc, "Содержание")
    contents = [
        "Введение",
        "1. Анализ технического задания",
        "   1.1. Функциональные требования",
        "   1.2. Нефункциональные требования",
        "   1.3. Выбор технологий",
        "   1.4. Взаимодействие с фронтенд-частью",
        "2. Проектирование системы",
        "   2.1. Архитектура приложения",
        "   2.2. Модель данных",
        "   2.3. Спецификация REST API",
        "   2.4. Аутентификация, авторизация и разграничение прав",
        "   2.5. Обработка ошибок",
        "   2.6. Хранение и отдача картинок",
        "3. Реализация",
        "   3.1. Конфигурация проекта",
        "   3.2. Сущности и репозитории",
        "   3.3. DTO и валидация",
        "   3.4. Маппинг Entity ↔ DTO",
        "   3.5. Сервисный слой",
        "   3.6. REST-контроллеры и OpenAPI-документация",
        "   3.7. Миграции базы данных",
        "   3.8. Работа с картинками",
        "   3.9. Обработка исключений",
        "4. Тестирование",
        "   4.1. Подход к тестированию",
        "   4.2. Интеграционные тесты",
        "   4.3. Unit-тесты мапперов",
        "   4.4. Запуск тестов",
        "5. Развёртывание и порядок запуска",
        "Заключение",
        "Список использованных источников",
    ]
    for item in contents:
        p = doc.add_paragraph()
        p.paragraph_format.first_line_indent = Cm(0)
        p.paragraph_format.line_spacing = 1.0
        p.paragraph_format.space_after = Pt(0)
        run = p.add_run(item)
        set_font(run, size=13, bold=False)

    page_break(doc)

    # ---------------------------------------------------------------- введение
    h1(doc, "Введение")
    para(doc, "Актуальность работы. Площадки объявлений (классифайды, C2C-маркетплейсы) "
              "являются одним из самых массовых типов веб-приложений: пользователи "
              "публикуют объявления о продаже вещей, просматривают чужие объявления, "
              "общаются в комментариях и обмениваются контактами. Задача такого сервиса — "
              "обеспечить надёжное хранение объявлений и пользовательских данных, "
              "разграничение прав доступа, загрузку и отдачу изображений, а также удобный "
              "и стабильный API для клиентского приложения.")
    para(doc, "В рамках дипломного проекта разрабатывается серверная часть площадки по "
              "перепродаже вещей. Фронтенд-часть предоставлена в готовом виде и "
              "распространяется как Docker-образ, поэтому основной задачей является "
              "проектирование и реализация backend-приложения на Java, полностью "
              "совместимого с предоставленным клиентом.")
    para(doc, "Цель работы — разработать backend-приложение площадки по перепродаже вещей, "
              "реализующее регистрацию и аутентификацию пользователей, разграничение ролей, "
              "CRUD-операции над объявлениями и комментариями, загрузку и отображение "
              "картинок, и покрыть ключевой функционал тестами.")
    para(doc, "Задачи работы:")
    for task in [
        "изучить техническое задание и спецификацию OpenAPI, определить состав "
        "эндпоинтов и DTO-классов;",
        "спроектировать модель данных (пользователь, объявление, комментарий) и схему "
        "базы данных PostgreSQL;",
        "реализовать слой доступа к данным на Spring Data JPA и миграции Liquibase;",
        "реализовать бизнес-логику в сервисном слое, включая проверку прав доступа "
        "по ролям USER и ADMIN;",
        "реализовать аутентификацию по HTTP Basic и хранение паролей в виде BCrypt-хешей;",
        "реализовать загрузку, хранение и отдачу картинок объявлений и аватарок;",
        "задокументировать API средствами springdoc-openapi и проверить работу "
        "через Swagger UI;",
        "написать интеграционные и unit-тесты, проверить стабильность сборки.",
    ]:
        bullet(doc, task)
    para(doc, "Объект исследования — процессы публикации и модерации объявлений на "
              "онлайн-площадке. Предмет исследования — архитектура и программная "
              "реализация серверной части такой площадки.")
    para(doc, "Практическая значимость. Полученное приложение может быть развёрнуто как "
              "самостоятельный сервис, использовано в качестве портфолио-проекта, а также "
              "является основой для дальнейшего развития: подключения уведомлений, "
              "модерации, платёжных сценариев и мобильного клиента.")

    # ------------------------------------------------------------- 1. анализ ТЗ
    page_break(doc)
    h1(doc, "1. Анализ технического задания")
    para(doc, "Согласно техническому заданию, требуется реализовать серверную часть "
              "площадки по перепродаже вещей. Фронтенд-часть предоставляется готовой и "
              "запускается в Docker; backend должен быть доступен по адресу "
              "http://localhost:8080 и полностью удовлетворять контракту API.")

    h2(doc, "1.1. Функциональные требования")
    para(doc, "Из технического задания выделены следующие функциональные блоки:")
    for item in [
        "авторизация и аутентификация пользователей;",
        "распределение ролей: USER (обычный пользователь) и ADMIN (администратор);",
        "CRUD-операции для объявлений: создание, чтение, обновление, удаление;",
        "CRUD-операции для комментариев к объявлениям;",
        "разграничение прав: администратор может изменять и удалять любые объявления и "
        "комментарии, пользователь — только свои;",
        "загрузка и отдача картинок объявлений и аватарок пользователей;",
        "получение объявлений авторизованного пользователя (страница профиля).",
    ]:
        bullet(doc, item)

    h2(doc, "1.2. Нефункциональные требования")
    para(doc, "Помимо функциональности, техническое задание задаёт требования к качеству "
              "кода и сопровождаемости:")
    for item in [
        "корректное форматирование, осмысленные имена классов, методов и переменных;",
        "отсутствие дублирования длиннее трёх строк, общие операции вынесены в сервисы и "
        "утилитарные методы;",
        "отсутствие закомментированного кода, недостижимых инструкций и неиспользуемых "
        "методов;",
        "соблюдение принципа единственной ответственности (SRP): каждый класс отвечает "
        "за одну задачу;",
        "покрытие кода тестами, приоритет — интеграционные тесты;",
        "документирование API: springdoc-openapi, аннотации @Schema, @Operation, "
        "@ApiResponse.",
    ]:
        bullet(doc, item)

    h2(doc, "1.3. Выбор технологий")
    para(doc, "Для реализации выбраны технологии, соответствующие стеку, который "
              "используется в учебной программе и на рынке Java-разработки. Выбор "
              "объясняется требованиями ТЗ (PostgreSQL, тесты, MapStruct, springdoc) и "
              "необходимостью запуска проекта на актуальной JDK.")
    table(
        doc,
        ["Технология", "Назначение", "Обоснование"],
        [
            ["Java 17 / JDK 27", "язык и среда выполнения",
             "Java 17 — целевая версия курса; проект собирается и запускается на JDK 27"],
            ["Spring Boot 4.1", "основа приложения",
             "актуальная версия Spring Framework, автоконфигурация, встроенный Tomcat"],
            ["Spring MVC", "REST API",
             "стандартный слой контроллеров, поддержка multipart-запросов"],
            ["Spring Data JPA / Hibernate", "доступ к данным",
             "декларативные репозитории, ленивые загрузки, JPQL-запросы"],
            ["PostgreSQL", "СУБД",
             "требуется по ТЗ; надёжная реляционная СУБД с поддержкой идентичности"],
            ["Liquibase", "миграции схемы БД",
             "версионирование схемы, одинаковые миграции в production и тестах"],
            ["Spring Security", "аутентификация и авторизация",
             "встроенная поддержка HTTP Basic, BCrypt, ролей и разграничения доступа"],
            ["MapStruct", "маппинг Entity ↔ DTO",
             "генерация мапперов на этапе компиляции, меньше ручного кода и ошибок"],
            ["Lombok", "сокращение шаблонного кода",
             "геттеры, сеттеры и конструкторы генерируются автоматически"],
            ["springdoc-openapi", "документация API",
             "Swagger UI и генерация OpenAPI 3 из контроллеров и DTO"],
            ["JUnit 6, MockMvc, Mockito", "тестирование",
             "интеграционные тесты HTTP-слоя и unit-тесты мапперов"],
            ["H2", "тестовая СУБД",
             "быстрые тесты без запуска PostgreSQL; те же Liquibase-миграции"],
        ],
        widths=[4.2, 4.8, 8.0],
        font_size=11,
    )

    h2(doc, "1.4. Взаимодействие с фронтенд-частью")
    para(doc, "Фронтенд — React-приложение, запускаемое в Docker на порту 3000. "
              "Взаимодействие с backend построено следующим образом:")
    for item in [
        "аутентификация — HTTP Basic: клиент кодирует пару «логин:пароль» в заголовок "
        "Authorization; вход дополнительно проверяется через POST /login;",
        "создание объявления — multipart/form-data: JSON-часть properties и файл image;",
        "обновление аватара и картинки объявления — multipart-запросы PATCH;",
        "картинки отдаются по ссылкам из полей image DTO; ссылка начинается с «/», клиент "
        "конкатенирует её с адресом сервера;",
        "для доступа с localhost:3000 настроен CORS.",
    ]:
        bullet(doc, item)
    para(doc, "В ходе анализа обнаружены расхождения между официальной спецификацией "
              "задания и фактическим контрактом фронтенда. Принятые решения:")
    table(
        doc,
        ["Расхождение", "Решение"],
        [
            ["Спецификация: POST /users/set_password; фронтенд отправляет PATCH",
             "реализованы оба метода, логика общая"],
            ["Фронтенд запрашивает GET /ads без авторизации (главная страница)",
             "GET /ads разрешён анонимно, остальные эндпоинты объявлений защищены"],
            ["Фронтенд ожидает 409 при повторной регистрации, спецификация — 400",
             "возвращается 400 согласно официальной спецификации задания"],
            ["Фронтенд не использует поле count в ответах списков, спецификация — требует",
             "поле count включено в ответы Ads и Comments"],
        ],
        widths=[9.0, 8.0],
        font_size=11,
    )

    # ------------------------------------------------------- 2. проектирование
    page_break(doc)
    h1(doc, "2. Проектирование системы")

    h2(doc, "2.1. Архитектура приложения")
    para(doc, "Приложение построено по классической многослойной архитектуре, что "
              "соответствует принципу единственной ответственности и упрощает "
              "тестирование каждого слоя:")
    table(
        doc,
        ["Слой", "Пакет", "Ответственность"],
        [
            ["Контроллеры", "controller",
             "приём HTTP-запросов, валидация DTO, коды ответов, OpenAPI-аннотации"],
            ["Сервисы", "service / service.impl",
             "бизнес-логика, проверка прав, транзакции"],
            ["Мапперы", "mapper",
             "преобразование Entity ↔ DTO (MapStruct)"],
            ["Репозитории", "repository",
             "доступ к данным (Spring Data JPA)"],
            ["Сущности", "entity", "отображение таблиц БД, связи между сущностями"],
            ["Безопасность", "security", "аутентификация, проверка прав, 401/403"],
            ["Хранилище картинок", "storage", "сохранение и чтение файлов"],
            ["Обработка ошибок", "exception", "единый формат ошибок API"],
            ["Конфигурация", "config", "Spring Security, OpenAPI, создание администратора"],
            ["Утилиты", "util", "формирование ссылок на картинки и ответов с изображением"],
        ],
        widths=[3.6, 4.4, 9.0],
        font_size=11,
    )
    para(doc, "Зависимости направлены «сверху вниз»: контроллеры вызывают сервисы, сервисы "
              "работают с репозиториями и мапперами. Сущности не покидают сервисный слой — "
              "наружу отдаются только DTO, что защищает API от случайного раскрытия "
              "служебных полей (например, хеша пароля).")

    h2(doc, "2.2. Модель данных")
    para(doc, "Модель данных включает три сущности: пользователь, объявление и комментарий. "
              "Таблицы создаются миграциями Liquibase; в БД хранятся только идентификаторы "
              "связей, без дублирования данных.")
    table(
        doc,
        ["Таблица", "Поле", "Тип", "Ограничения / смысл"],
        [
            ["users", "id", "int", "первичный ключ, автогенерация"],
            ["users", "email", "varchar(32)", "уникальный логин пользователя"],
            ["users", "password", "varchar(255)", "BCrypt-хеш пароля"],
            ["users", "first_name, last_name", "varchar(16)", "имя и фамилия"],
            ["users", "phone", "varchar(20)", "телефон в формате +7 ..."],
            ["users", "role", "varchar(10)", "USER или ADMIN"],
            ["users", "image", "varchar(255)", "имя файла аватара (может быть NULL)"],
            ["ads", "id", "int", "первичный ключ"],
            ["ads", "author_id", "int", "внешний ключ на users.id"],
            ["ads", "title", "varchar(32)", "заголовок объявления"],
            ["ads", "price", "int", "цена, 0…10 000 000"],
            ["ads", "description", "varchar(64)", "описание"],
            ["ads", "image", "varchar(255)", "имя файла картинки (может быть NULL)"],
            ["comments", "id", "int", "первичный ключ"],
            ["comments", "ad_id", "int", "внешний ключ на ads.id"],
            ["comments", "author_id", "int", "внешний ключ на users.id"],
            ["comments", "text", "varchar(64)", "текст комментария"],
            ["comments", "created_at", "timestamp", "дата и время создания"],
        ],
        widths=[3.0, 4.6, 3.2, 6.2],
        font_size=11,
    )
    para(doc, "Связи: пользователь 1 — N объявления; объявление 1 — N комментарии; "
              "пользователь 1 — N комментарии. Все связи объявлены как ManyToOne с "
              "FetchType.LAZY, чтобы избежать преждевременной загрузки данных. Для списков, "
              "где имя автора нужно сразу, используется @EntityGraph — это устраняет "
              "проблему N+1 запросов.")

    h2(doc, "2.3. Спецификация REST API")
    table(
        doc,
        ["Метод", "Путь", "Доступ", "Назначение", "Коды"],
        [
            ["POST", "/register", "аноним", "регистрация", "201, 400"],
            ["POST", "/login", "аноним", "проверка логина и пароля", "200, 401"],
            ["GET", "/users/me", "авторизован", "профиль текущего пользователя", "200, 401"],
            ["PATCH", "/users/me", "авторизован", "обновление профиля", "200, 400, 401"],
            ["PATCH", "/users/me/image", "авторизован", "загрузка аватара", "200, 400, 401"],
            ["POST/PATCH", "/users/set_password", "авторизован", "смена пароля", "200, 400, 401"],
            ["GET", "/ads", "аноним", "все объявления", "200"],
            ["POST", "/ads", "авторизован", "создание объявления (multipart)", "201, 400, 401"],
            ["GET", "/ads/me", "авторизован", "объявления текущего пользователя", "200, 401"],
            ["GET", "/ads/{id}", "авторизован", "подробно об объявлении", "200, 401, 404"],
            ["PATCH", "/ads/{id}", "авторизован", "обновление объявления", "200, 400, 401, 403, 404"],
            ["DELETE", "/ads/{id}", "авторизован", "удаление объявления", "204, 401, 403, 404"],
            ["PATCH", "/ads/{id}/image", "авторизован", "обновление картинки", "200, 400, 401, 403, 404"],
            ["GET", "/ads/{id}/comments", "авторизован", "комментарии объявления", "200, 401, 404"],
            ["POST", "/ads/{id}/comments", "авторизован", "добавление комментария", "200, 400, 401, 404"],
            ["PATCH", "/ads/{adId}/comments/{commentId}", "авторизован", "обновление комментария",
             "200, 400, 401, 403, 404"],
            ["DELETE", "/ads/{adId}/comments/{commentId}", "авторизован", "удаление комментария",
             "200, 401, 403, 404"],
            ["GET", "/ads/image/{id}", "аноним", "картинка объявления", "200, 404"],
            ["GET", "/users/image/{id}", "аноним", "аватар пользователя", "200, 404"],
        ],
        widths=[2.2, 5.6, 2.9, 5.6, 3.2],
        font_size=10,
    )

    h2(doc, "2.4. Аутентификация, авторизация и разграничение прав")
    para(doc, "Аутентификация выполнена по схеме HTTP Basic, поскольку именно её "
              "использует предоставленный фронтенд. Сессии не используются: приложение "
              "stateless, каждый запрос содержит заголовок Authorization. Пароли хранятся "
              "только в виде BCrypt-хешей, проверка выполняется методом matches.")
    para(doc, "Авторизация построена на ролях Spring Security: USER и ADMIN. Проверка прав "
              "на изменение объектов вынесена в отдельный компонент AccessService:")
    for item in [
        "пользователь может изменять и удалять только свои объявления и комментарии;",
        "администратор может изменять и удалять любые объявления и комментарии;",
        "попытка изменить чужой объект возвращает 403 Forbidden;",
        "неавторизованный запрос к защищённому эндпоинту возвращает 401 Unauthorized.",
    ]:
        bullet(doc, item)
    para(doc, "Без авторизации доступны только регистрация, вход, документация Swagger, "
              "список объявлений (для главной страницы) и картинки (браузер загружает их "
              "тегом img без заголовка Authorization).")

    h2(doc, "2.5. Обработка ошибок")
    para(doc, "Все ошибки обрабатываются централизованно в GlobalExceptionHandler и "
              "возвращаются в едином формате {\"message\": \"...\"}. Это упрощает обработку "
              "ошибок на клиенте и исключает попадание стектрейсов в ответы.")
    table(
        doc,
        ["Исключение", "HTTP-статус", "Когда возникает"],
        [
            ["NotFoundException", "404", "объект не найден"],
            ["BadRequestException", "400", "некорректные данные, занятый логин, неверный файл"],
            ["UnauthorizedException", "401", "неверный текущий пароль"],
            ["AccessDeniedException", "403", "попытка изменить чужой объект"],
            ["MethodArgumentNotValidException", "400", "ошибки валидации DTO"],
            ["HttpMessageNotReadableException", "400", "некорректный JSON"],
            ["MissingServletRequestPartException", "400", "не передана часть multipart-запроса"],
            ["MaxUploadSizeExceededException", "400", "превышен размер файла"],
            ["Exception", "500", "непредвиденная ошибка (логируется)"],
        ],
        widths=[7.0, 3.0, 7.0],
        font_size=11,
    )

    h2(doc, "2.6. Хранение и отдача картинок")
    para(doc, "По рекомендации ТЗ выбрано хранение картинок в файловой системе: в БД "
              "сохраняется только имя файла, а сами файлы лежат в каталоге, задаваемом "
              "свойством app.images.dir (по умолчанию images). Это уменьшает размер БД, "
              "ускоряет чтение и позволяет позже вынести файлы в объектное хранилище.")
    for item in [
        "имя файла генерируется как UUID + расширение; расширение проверяется по белому "
        "списку (jpg, jpeg, png, gif, webp);",
        "загружаемый файл обязан иметь MIME-тип image/*, иначе возвращается 400;",
        "при обновлении картинки старый файл удаляется, чтобы не накапливать мусор;",
        "при удалении объявления удаляются его комментарии, запись объявления и файл картинки;",
        "чтение файла защищено от path traversal: итоговый путь проверяется на принадлежность "
        "каталогу картинок;",
        "в ответах DTO image содержит ссылку вида /ads/image/{id} или /users/image/{id}, "
        "причём null, если картинка не загружена;",
        "отдача картинки сопровождается заголовком Cache-Control: no-store, чтобы после "
        "обновления браузер не показывал старую версию.",
    ]:
        bullet(doc, item)

    # --------------------------------------------------------- 3. реализация
    page_break(doc)
    h1(doc, "3. Реализация")
    h2(doc, "3.1. Конфигурация проекта")
    para(doc, "Проект собран Maven. В pom.xml подключены: spring-boot-starter-webmvc, "
              "spring-boot-starter-data-jpa, spring-boot-starter-security, "
              "spring-boot-starter-validation, spring-boot-starter-liquibase, драйвер "
              "PostgreSQL, MapStruct, Lombok, springdoc-openapi и тестовые зависимости "
              "(H2, spring-boot-starter-test, spring-security-test). Для корректной "
              "совместной работы Lombok и MapStruct настроены annotationProcessorPaths в "
              "порядке: lombok, mapstruct-processor, lombok-mapstruct-binding.")
    para(doc, "Параметры подключения к БД вынесены в application.properties и могут быть "
              "переопределены переменными окружения DB_URL, DB_USERNAME, DB_PASSWORD. "
              "Hibernate работает в режиме ddl-auto=validate: схему создаёт только "
              "Liquibase, а Hibernate проверяет соответствие сущностей схеме.")

    h2(doc, "3.2. Сущности и репозитории")
    para(doc, "Сущности UserEntity, AdEntity и CommentEntity отображают таблицы users, ads и "
              "comments. Идентификаторы генерируются стратегией IDENTITY. Связи объявлены "
              "как @ManyToOne(fetch = FetchType.LAZY). Репозитории расширяют JpaRepository; "
              "для выборки автора без N+1 используются @EntityGraph-методы и производные "
              "запросы (например, findAllByAuthorEmailOrderByIdDesc).")
    code(doc, """
public interface AdRepository extends JpaRepository<AdEntity, Integer> {

    @Override
    @EntityGraph(attributePaths = "author")
    List<AdEntity> findAll();

    @Override
    @EntityGraph(attributePaths = "author")
    Optional<AdEntity> findById(Integer id);

    @EntityGraph(attributePaths = "author")
    List<AdEntity> findAllByAuthorEmailOrderByIdDesc(String email);
}
""")

    h2(doc, "3.3. DTO и валидация")
    para(doc, "DTO-классы повторяют схемы OpenAPI: Login, Register, NewPassword, User, "
              "UpdateUser, CreateOrUpdateAd, Ad, Ads, ExtendedAd, CreateOrUpdateComment, "
              "Comment, Comments. Каждое поле снабжено аннотацией @Schema с описанием и "
              "примером, а ограничения спецификации (длины, диапазон цены, формат телефона) "
              "проверяются Bean Validation: @NotBlank, @Size, @Min, @Max, @Pattern.")
    code(doc, """
@NotBlank(message = "Заголовок не может быть пустым")
@Size(min = 4, max = 32)
private String title;

@NotNull
@Min(0) @Max(10_000_000)
private Integer price;
""")

    h2(doc, "3.4. Маппинг Entity ↔ DTO")
    para(doc, "Маппинг реализован библиотекой MapStruct: интерфейсы UserMapper, AdMapper и "
              "CommentMapper преобразуют сущности в DTO и обратно, а реализация генерируется "
              "на этапе компиляции. Для вычисляемых полей (ссылки на картинки, время "
              "создания в миллисекундах) используются @AfterMapping-методы, для частичного "
              "обновления профиля — NullValuePropertyMappingStrategy.IGNORE: поля, пришедшие "
              "как null, не затирают существующие значения.")

    h2(doc, "3.5. Сервисный слой")
    para(doc, "Сервисы разделены по сущностям: AuthServiceImpl, UserServiceImpl, "
              "AdServiceImpl, CommentServiceImpl, ImageServiceImpl. Каждый метод обёрнут в "
              "транзакцию (@Transactional), чтение помечено readOnly. Перед изменением или "
              "удалением объявления/комментария вызывается AccessService.checkCanModify, "
              "который пропускает владельца и администратора и возвращает 403 остальным.")

    h2(doc, "3.6. REST-контроллеры и OpenAPI-документация")
    para(doc, "Контроллеры тонкие: принимают запрос, валидируют DTO, вызывают сервис и "
              "возвращают ResponseEntity с нужным статусом. Все эндпоинты документированы "
              "аннотациями @Operation и @ApiResponse, DTO — @Schema, что позволяет "
              "пользоваться Swagger UI по адресу /swagger-ui.html. Схема безопасности "
              "basicAuth добавлена в OpenAPI-конфигурацию, поэтому защищённые запросы можно "
              "выполнять прямо из Swagger UI.")
    code(doc, """
@Operation(summary = "Добавление объявления", operationId = "addAd")
@PostMapping(value = "/ads", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
public ResponseEntity<Ad> addAd(
        Principal principal,
        @RequestPart("properties") @Valid CreateOrUpdateAd properties,
        @RequestPart("image") MultipartFile image) {
    Ad ad = adService.addAd(principal.getName(), properties, image);
    return ResponseEntity.status(HttpStatus.CREATED).body(ad);
}
""")

    h2(doc, "3.7. Миграции базы данных")
    para(doc, "Схема БД описана Liquibase-миграциями в формате YAML: changeSet "
              "001-create-users создаёт таблицу пользователей, 002-create-ads — таблицу "
              "объявлений с внешним ключом на users и индексом по author_id, "
              "003-create-comments — таблицу комментариев с внешними ключами и индексами. "
              "Первичные ключи объявлены как autoIncrement, поэтому одна и та же миграция "
              "работает и в PostgreSQL, и в H2, используемой в тестах.")

    h2(doc, "3.8. Работа с картинками")
    para(doc, "FileSystemImageStorage инкапсулирует работу с файловой системой: сохраняет "
              "файл под UUID-именем, читает байты и удаляет файл. ImageServiceImpl "
              "проверяет, что файл передан и является изображением, обновляет имя файла в "
              "сущности и удаляет старый файл. ImageController отдаёт байты по путям "
              "/ads/image/{id} и /users/image/{id}, определяя MIME-тип по расширению. "
              "ImageResponse формирует ответ с Cache-Control: no-store.")
    para(doc, "При создании объявления картинка обязательна (multipart-часть image), а "
              "JSON-описание передаётся отдельной частью properties; Spring автоматически "
              "десериализует её в CreateOrUpdateAd и валидирует.")

    h2(doc, "3.9. Обработка исключений")
    para(doc, "Доменные исключения NotFoundException, BadRequestException, "
              "UnauthorizedException и AccessDeniedException обрабатываются в "
              "GlobalExceptionHandler и преобразуются в HTTP-коды 404, 400, 401 и 403 "
              "соответственно. Ошибки валидации собираются в одно сообщение с перечислением "
              "полей; непредвиденные ошибки логируются и возвращаются как 500 без раскрытия "
              "деталей реализации.")

    # -------------------------------------------------------- 4. тестирование
    page_break(doc)
    h1(doc, "4. Тестирование")
    h2(doc, "4.1. Подход к тестированию")
    para(doc, "Тестирование построено по принципу «приоритет интеграционным тестам»: "
              "основной сценарий проверяется через HTTP-слой (MockMvc) на реальной "
              "конфигурации Spring и реальных Liquibase-миграциях, только вместо PostgreSQL "
              "используется H2 в памяти. Это позволяет проверить связку "
              "контроллер → сервис → репозиторий → БД и цепочку Spring Security. "
              "Мапперы, не содержащие внешних зависимостей, покрыты быстрыми unit-тестами.")
    para(doc, "Тестовая конфигурация вынесена в профиль test (application-test.properties): "
              "H2 в режиме in-memory, ddl-auto=validate, те же миграции Liquibase, отдельная "
              "папка для картинок. Перед каждым тестом таблицы очищаются, поэтому тесты "
              "независимы друг от друга.")

    h2(doc, "4.2. Интеграционные тесты")
    table(
        doc,
        ["Тестовый класс", "Что проверяется"],
        [
            ["AuthIntegrationTest",
             "регистрация (201), дубликат логина (400), валидация пароля (400), вход (200/401), "
             "401 на защищённом эндпоинте, публичный список объявлений"],
            ["UserIntegrationTest",
             "профиль пользователя, частичное обновление, валидация, смена пароля POST и PATCH, "
             "неверный текущий пароль (401), загрузка аватара и его отдача"],
            ["AdIntegrationTest",
             "создание объявления с картинкой, публичный список, свои объявления, подробная "
             "информация, 404, обновление и удаление своих объектов, 403 на чужие, "
             "права администратора, каскадное удаление комментариев, обновление картинки"],
            ["CommentIntegrationTest",
             "добавление и список комментариев, 404 для чужого объявления, валидация текста, "
             "401 без авторизации, обновление и удаление своих, 403 на чужие, права администратора"],
            ["AdsApplicationTests", "поднятие контекста Spring (проверка конфигурации)"],
        ],
        widths=[5.0, 12.0],
        font_size=11,
    )
    para(doc, "Всего в проекте более 30 интеграционных тестов, покрывающих успешные "
              "сценарии, ошибочные коды (400, 401, 403, 404) и разграничение прав.")

    h2(doc, "4.3. Unit-тесты мапперов")
    for item in [
        "UserMapperTest — преобразование Entity → DTO (включая ссылку на аватар), "
        "Register → Entity (username становится email, пароль не маппится), частичное "
        "обновление без затирания null-полями;",
        "AdMapperTest — id → pk, id автора, ссылка на картинку, подробный DTO с данными "
        "автора, обёртка Ads с количеством;",
        "CommentMapperTest — id → pk, дата в миллисекундах, ссылка на аватар автора, "
        "обёртка Comments.",
    ]:
        bullet(doc, item)

    h2(doc, "4.4. Запуск тестов")
    para(doc, "Тесты запускаются командой mvn test (или через IntelliJ IDEA: правый клик по "
              "каталогу src/test → Run 'All Tests'). Для тестов не нужен PostgreSQL: H2 "
              "поднимается автоматически, миграции Liquibase применяются при старте "
              "контекста. Успешный прогон завершается сообщением BUILD SUCCESS.")

    # ------------------------------------------------------ 5. запуск
    page_break(doc)
    h1(doc, "5. Развёртывание и порядок запуска")
    para(doc, "Порядок локального запуска проекта:")
    for item in [
        "Установить PostgreSQL и создать базу данных: psql -U postgres -c \"CREATE DATABASE ads;\" "
        "(либо через pgAdmin/DataGrip).",
        "При необходимости изменить параметры подключения в application.properties или "
        "задать переменные окружения DB_URL, DB_USERNAME, DB_PASSWORD.",
        "Открыть проект в IntelliJ IDEA как Maven-проект и запустить класс AdsApplication "
        "(или выполнить mvn spring-boot:run).",
        "Убедиться, что миграции Liquibase применились: в БД появились таблицы users, ads, "
        "comments и служебные таблицы Liquibase.",
        "Проверить API через Swagger UI: http://localhost:8080/swagger-ui.html.",
        "Запустить фронтенд: docker run -p 3000:3000 --rm ghcr.io/dmitry-bizin/front-react-avito:v1.21 "
        "и открыть http://localhost:3000.",
        "Войти администратором (admin@skypro.ru / admin12345) или зарегистрировать нового "
        "пользователя через интерфейс.",
        "Прогнать тесты: mvn test.",
    ]:
        bullet(doc, item)
    para(doc, "При первом запуске DataInitializer создаёт администратора, если пользователя с "
              "таким логином ещё нет. Логин и пароль администратора задаются в "
              "application.properties, поэтому в коде нет захардкоженных паролей. Папка для "
              "картинок создаётся автоматически; в git она не попадает.")

    # -------------------------------------------------------------- заключение
    h1(doc, "Заключение")
    para(doc, "В ходе дипломной работы разработана серверная часть площадки по перепродаже "
              "вещей, полностью совместимая с предоставленным фронтендом. Реализованы "
              "регистрация и аутентификация по HTTP Basic, разграничение ролей USER и ADMIN, "
              "CRUD-операции над объявлениями и комментариями с проверкой прав, загрузка и "
              "отдача картинок, документирование API через springdoc-openapi, миграции "
              "Liquibase и автоматические тесты.")
    para(doc, "Приложение построено по многослойной архитектуре: контроллеры, сервисы, "
              "репозитории, мапперы и DTO разделены по ответственности, сущности не покидают "
              "сервисный слой, ошибки обрабатываются централизованно. Использование "
              "MapStruct, Lombok и Spring Data JPA позволило сократить объём шаблонного кода, "
              "а связка MockMvc + H2 + Liquibase — проверять реальные сценарии без запуска "
              "внешней СУБД.")
    para(doc, "Направления развития проекта: замена HTTP Basic на JWT и refresh-токены, "
              "добавление пагинации и фильтрации объявлений, модерация и жалобы, уведомления "
              "и чат между пользователями, вынос картинок в S3-совместимое хранилище, "
              "контейнеризация приложения и CI/CD, а также подключение Testcontainers для "
              "тестов на реальном PostgreSQL.")

    # ---------------------------------------------------------------- источники
    h1(doc, "Список использованных источников")
    sources = [
        "Spring Boot Reference Documentation. URL: https://docs.spring.io/spring-boot/",
        "Spring Framework Documentation. URL: https://docs.spring.io/spring-framework/",
        "Spring Security Reference. URL: https://docs.spring.io/spring-security/reference/",
        "Spring Data JPA Reference Documentation. URL: https://docs.spring.io/spring-data/jpa/reference/",
        "MapStruct Documentation. URL: https://mapstruct.org/documentation/",
        "Liquibase Documentation. URL: https://docs.liquibase.com/",
        "PostgreSQL Documentation. URL: https://www.postgresql.org/docs/",
        "springdoc-openapi Documentation. URL: https://springdoc.org/",
        "Jakarta Bean Validation Specification. URL: https://jakarta.ee/specifications/bean-validation/",
        "Lombok Documentation. URL: https://projectlombok.org/",
        "Техническое задание на дипломный проект Skypro. Репозиторий с шаблоном и спецификацией: "
        "https://github.com/skypro-backend/example-for-graduate-work",
        "Исходный код фронтенд-части: https://github.com/dmitry-bizin/front-react-avito",
    ]
    for index, source in enumerate(sources, start=1):
        p = doc.add_paragraph()
        p.paragraph_format.first_line_indent = Cm(0)
        p.paragraph_format.line_spacing = 1.5
        p.paragraph_format.alignment = WD_ALIGN_PARAGRAPH.JUSTIFY
        run = p.add_run(f"{index}. {source}")
        set_font(run, size=12)

    os.makedirs(os.path.dirname(OUTPUT), exist_ok=True)
    doc.save(OUTPUT)
    print("Saved:", OUTPUT)


if __name__ == "__main__":
    build()
