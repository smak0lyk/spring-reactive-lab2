# Лабораторна робота №3

Створення структури PostgreSQL через Flyway для обліку звернень клієнтів.

## Запуск у Windows

1. У pgAdmin підключіться до свого PostgreSQL. Створіть порожню базу lab3 через Databases → Create → Database.
2. Відкрийте pom.xml в IntelliJ IDEA і дочекайтеся імпорту Maven.
3. Відкрийте PowerShell у корені проєкту. Задайте пароль свого PostgreSQL і запустіть застосунок.

```powershell
$env:DB_PASSWORD = "ВАШ_ПАРОЛЬ_POSTGRES"
.\mvnw.cmd spring-boot:run
```

Типові параметри — localhost, порт 5432, база lab3, користувач postgres.
Якщо ваш сервер використовує інші параметри, задайте їх у цьому самому PowerShell перед запуском.

```powershell
$env:DB_HOST = "localhost"
$env:DB_PORT = "5433"
$env:DB_NAME = "lab3"
$env:DB_USER = "postgres"
```

У Run Configuration IntelliJ ці самі значення можна задати через Environment variables.
Пароль задається через DB_PASSWORD.

## Міграції

Файли лежать у src/main/resources/db/migration. У назві кожного файла між номером версії й описом стоять два символи підкреслення.

- V1__Initial_db.sql створює message за прикладом методички.
- V2__Initial_db.sql створює clients, service_categories і service_requests із первинними та зовнішніми ключами.

Flyway підключається через JDBC, а реактивний доступ налаштовано через R2DBC.
Для автоматичної інтеграції Flyway зі Spring Boot 4 додано spring-boot-starter-flyway.
Таблиці описують класи Client, ServiceCategory і ServiceRequest із лабораторної №2.
Об’єктні посилання client та category представлені в БД полями client_id та category_id.
Існуючі HTTP-маршрути демонструють дані з пам’яті. CRUD через БД у цій роботі не реалізовано.

## Перевірка в pgAdmin

Після запуску оновіть Schemas → public → Tables. Виконайте в Query Tool:

```sql
SELECT version, description, script, success
FROM flyway_schema_history
ORDER BY installed_rank;

SELECT table_name
FROM information_schema.tables
WHERE table_schema = 'public'
ORDER BY table_name;

SELECT tc.table_name, kcu.column_name,
       ccu.table_name AS referenced_table,
       ccu.column_name AS referenced_column
FROM information_schema.table_constraints tc
JOIN information_schema.key_column_usage kcu
  ON tc.constraint_name = kcu.constraint_name
 AND tc.constraint_schema = kcu.constraint_schema
JOIN information_schema.constraint_column_usage ccu
  ON tc.constraint_name = ccu.constraint_name
 AND tc.constraint_schema = ccu.constraint_schema
WHERE tc.constraint_type = 'FOREIGN KEY'
  AND tc.table_schema = 'public';
```

Очікуються дві успішні міграції, таблиці message, clients, service_categories,
service_requests, flyway_schema_history і два зовнішні ключі service_requests.

Повторний запуск перевіряє контрольні суми й застосовує тільки нові міграції.
Застосовані V1 та V2 надалі змінювати не потрібно, наступні зміни оформлюйте файлом V3__Description.sql.

## Тест

У тому самому PowerShell із налаштованими DB_PASSWORD та іншими параметрами:

```powershell
.\mvnw.cmd clean test
```

Для звіту можна зробити скриншот db/migration в IDEA та результатів SQL-запитів у pgAdmin.
