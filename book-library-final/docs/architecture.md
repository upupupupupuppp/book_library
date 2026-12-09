# Архитектура Book Library (C4)

## C1 — Context
Сотрудник/читатель взаимодействует с системой через REST-клиент (curl/Postman или клиентское приложение). Система управляет каталогом, читателями и выдачами. Внешних интеграций в текущей версии нет.

## C2 — Container
Система состоит из трёх Spring Boot REST-контейнеров: Book Service (8080), User Service (8081), Loan Service (8082), а также PostgreSQL 16. Все контейнеры находятся в сети `library-network`. Loan Service вызывает Book Service и User Service по HTTP. Каждый сервис использует свою таблицу в общей учебной базе данных PostgreSQL.

## C3 — Component
- Book Service: `BookController` — публичный CRUD API; `BookAvailabilityController` — внутреннее изменение доступности; `BookRepository` — Spring Data JPA; `Book` — сущность.
- User Service: `UserController` — API читателей; `UserRepository` — доступ к данным; `LibraryUser` — сущность.
- Loan Service: `LoanController` — сценарии выдачи/возврата и HTTP-вызовы зависимостей; `LoanRepository` — доступ к выдачам; `Loan` — сущность; `HttpConfig` — RestTemplate.

## Протоколы
- Клиент → сервисы: HTTP/JSON.
- Loan Service → Book Service и User Service: HTTP/JSON внутри Docker-сети.
- Сервисы → PostgreSQL: JDBC через Spring Data JPA.
