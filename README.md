Лабораторная работа №7. Работа с базой данных SQLite и CRUD-операции
В проекте сделан API для отзывов о товарах на Java, Spring Boot и SQLite. При первом запуске программа создаёт файл data/reviews.db и таблицу reviews. У отзыва есть id, product_id, rating (оценка от 1 до 5), comment и created_at.
ReviewController принимает HTTP-запросы. ReviewService проверяет данные и вызывает ReviewRepository. ReviewRepository — интерфейс операций с отзывами, а SqliteReviewRepository выполняет SQL-запросы к SQLite. Если оценка не входит в диапазон 1–5, сервер отвечает кодом 400.
Маршруты:
GET /api/reviews — все отзывы, отсортированные по дате от новых к старым.
GET /api/reviews?product_id=12 — отзывы товара с id 12.
GET /api/reviews/1 — отзыв с id 1.
POST /api/reviews — добавить отзыв.
PUT /api/reviews/1 — изменить отзыв с id 1.
DELETE /api/reviews/1 — удалить отзыв с id 1.
GET /api/products/12/avgRating — средняя оценка товара с id 12. Среднее вычисляется в SQLite с помощью AVG(rating). Если отзывов нет, avgRating равен null.
Запуск: установить JDK 21, открыть папку проекта в IntelliJ IDEA как Maven-проект и запустить класс Lab7Application. Сервер будет доступен по адресу http://localhost:8080. Можно также выполнить в папке проекта команду mvn spring-boot:run.
Пример добавления отзыва в PowerShell:
Invoke-RestMethod -Uri http://localhost:8080/api/reviews -Method Post -ContentType 'application/json' -Body '{"product_id":12,"rating":5,"comment":"Good product"}'
После добавления откройте в браузере http://localhost:8080/api/reviews?product_id=12 и http://localhost:8080/api/products/12/avgRating. Для PUT используется такой же JSON, а удаление выполняется командой Invoke-RestMethod -Uri http://localhost:8080/api/reviews/1 -Method Delete.
Отдельный сайт для этой работы не требуется: результатом являются база данных и работающие API-маршруты. Файл базы данных создаётся локально и не добавляется в Git