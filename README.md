# Лабораторна робота №4 — Spring WebFlux і R2DBC

Проєкт продовжує лабораторну №3. Flyway створює схему через JDBC, а репозиторії працюють із PostgreSQL через R2DBC.

## Запуск у Windows

1. У pgAdmin створіть порожню базу lab3, якщо її ще немає. Можна використати базу з лабораторної №3.
2. Відкрийте pom.xml в IntelliJ IDEA та дочекайтеся імпорту Maven.
3. Відкрийте PowerShell у корені проєкту, задайте пароль свого PostgreSQL і запустіть застосунок.

```powershell
$env:DB_PASSWORD = "ВАШ_ПАРОЛЬ_POSTGRES"
.\mvnw.cmd spring-boot:run
```

За замовчуванням використовується localhost:5432, база lab3 і користувач postgres.
Інші параметри можна задати через DB_HOST, DB_PORT, DB_NAME і DB_USER.
Якщо запускаєте через зелену кнопку IDEA, додайте ці змінні в Environment variables відповідної Run Configuration.

Міграції V1 та V2 з попередньої роботи збережені. Нові міграції для цієї роботи не потрібні.

## Структура

- entity — Message, Client, ServiceCategory і ServiceRequest з @Id та @Table.
- repository — чотири інтерфейси ReactiveCrudRepository.
- service — реактивна робота з даними через Mono та Flux.
- controller — HTTP-маршрути й обробка помилок.

ServiceRequest посилається на Client та ServiceCategory через clientId і categoryId.
Ці поля відображаються на client_id і category_id у базі. JSON звернення має такий вигляд:

```json
{
  "clientId": 1,
  "categoryId": 1,
  "description": "Потрібна консультація"
}
```

Спочатку створіть клієнта й категорію, потім використайте отримані ID для звернення.
Для видалення виконуйте зворотний порядок — звернення, клієнт, категорія.

## Маршрути

| Метод | Шлях | Результат |
| --- | --- | --- |
| POST | /controller | Створення повідомлення, 201 |
| GET | /controller?start=0&count=3 | Список повідомлень, 200 |
| POST | /api/clients | Створення клієнта, 201 |
| GET | /api/clients | Усі клієнти, 200 |
| GET | /api/clients/{id} | Клієнт за ID, 200 |
| PUT | /api/clients/{id} | Заміна даних клієнта, 200 |
| DELETE | /api/clients/{id} | Видалення клієнта, 204 |

Для категорій і звернень ті самі CRUD-методи доступні за /api/categories і /api/requests.

ID створюється базою. Під час POST поле id з тіла запиту ігнорується.
Під час PUT ID визначається шляхом запиту. PUT передає повний набір змінюваних полів.
Для невідомого ID повертається 404. Некоректні дані дають 400.
Невідомі зовнішні ключі або видалення запису, на який посилається звернення, дають 409.
Для повідомлень start має бути >= 0, а count — від 1 до 100.

Маршрути /, /hello, /users і /clients із лабораторної №2 збережені як демонстраційні.
Для CRUD із базою використовуйте маршрути з префіксом /api.

## Postman

1. Відкрийте Postman і натисніть Import.
2. Виберіть postman/Lab4_R2DBC.postman_collection.json.
3. У Variables колекції перевірте baseUrl — http://localhost:8080.
4. Натисніть Run collection і запустіть усі запити в заданому порядку.

Колекція містить 36 запитів і автоматичні перевірки HTTP-кодів, збережених значень та обмежень.
ID нових записів автоматично передаються в наступні запити.
Наприкінці колекція видаляє створені нею звернення, клієнта й категорію.
Демонстраційне повідомлення залишається для перегляду через GET /controller.
Колекція не видаляє інші записи.

Колекцію також можна виконати офіційним інструментом Postman Newman:

```powershell
npx newman run postman/Lab4_R2DBC.postman_collection.json
```

## Перевірка збірки

У тому самому PowerShell із заданими параметрами БД:

```powershell
.\mvnw.cmd clean test
```

## Перевірка в pgAdmin

```sql
SELECT * FROM message ORDER BY id;
SELECT * FROM clients ORDER BY id;
SELECT * FROM service_categories ORDER BY id;
SELECT * FROM service_requests ORDER BY id;
SELECT version, script, success FROM flyway_schema_history ORDER BY installed_rank;
```
