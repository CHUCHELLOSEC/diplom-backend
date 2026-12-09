-- Скрипт создания базы данных для проекта.
-- Выполнить от имени суперпользователя postgres:
--   psql -U postgres -f scripts/create-database.sql
-- Таблицы создавать не нужно: их создаст Liquibase при первом запуске приложения.

CREATE DATABASE ads;
