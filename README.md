# Система управління автосервісом (Car Service Management System)

Вебзастосунок на базі **Spring Boot 4**, **PostgreSQL** та **Flyway** для обліку клієнтів, автомобілів, механіків і повного життєвого циклу замовлень на ремонт через REST API.

## Вимоги
- **Java**: 25
- **Збірка**: Apache Maven 3.9+ або вбудований Maven Wrapper (`.\mvnw`)
- **База даних**: PostgreSQL 16+ (для локального запуску застосунку)
- **Docker Desktop**: для автоматичного запуску PostgreSQL у Testcontainers під час інтеграційних та E2E-тестів

---

## Збірка та запуск застосунку

### 1. Підготовка бази даних
Створіть локальну базу даних PostgreSQL `car_service_db` відповідно до налаштувань у `src/main/resources/application.yml`. Під час запуску застосунку **Flyway** автоматично застосує міграції з `src/main/resources/db/migration`.

### 2. Компіляція проєкту
```bash
.\mvnw clean compile