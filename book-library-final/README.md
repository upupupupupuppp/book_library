# Book Library Microservices

Учебная микросервисная система библиотеки книг. Проект состоит из трёх самостоятельных REST-сервисов на Java 17 / Spring Boot и PostgreSQL 16. Сервисы запускаются одной командой через Docker Compose.

## 1. Идея и пользовательский сценарий

Система помогает вести каталог книг и читателей, а также оформлять выдачу и возврат книг.

**Основной сценарий:** сотрудник библиотеки добавляет книгу и читателя; читатель получает книгу; Loan Service проверяет читателя через User Service и наличие книги через Book Service; при успешной выдаче книга помечается недоступной; при возврате статус книги снова становится доступным.

## 2. Сервисы

| Сервис | Порт | Ответственность | Основные API |
|---|---:|---|---|
| Book Service | 8080 | Каталог, CRUD книг, доступность | `GET/POST /books`, `GET/PUT/DELETE /books/{id}`, `PUT /internal/books/{id}/availability` |
| User Service | 8081 | Читатели и профили | `GET/POST /users`, `GET/PUT/DELETE /users/{id}` |
| Loan Service | 8082 | Выдача, возврат, история | `POST /loans`, `GET /loans`, `GET /loans/{id}`, `GET /loans/user/{userId}`, `PUT /loans/{id}/return` |
| PostgreSQL | 5432 внутри сети | Постоянное хранение | Таблицы `books`, `library_users`, `loans` |

Каждый backend-сервис имеет собственные исходники, `pom.xml` и Dockerfile. PostgreSQL — отдельный инфраструктурный контейнер, а не микросервис.

## 3. Взаимодействие

Loan Service выполняет HTTP-запросы:

1. `GET user-service:8081/users/{id}` — проверяет существование читателя.
2. `GET book-service:8080/books/{id}` — проверяет существование и доступность книги.
3. `PUT book-service:8080/internal/books/{id}/availability` — меняет доступность при выдаче/возврате.
4. Сохраняет запись выдачи в таблицу `loans`.

Все контейнеры находятся в общей Docker-сети `library-network`. Внутри контейнеров сервисы обращаются друг к другу по DNS-именам Compose, а не через `localhost`.

## 4. Технологии

- Java 17
- Spring Boot 3.2.5
- Spring Web, Spring Data JPA, Hibernate
- PostgreSQL 16
- Maven
- Docker, Docker Compose
- curl / Postman

## 5. Структура репозитория

```text
book-library-microservices/
├── book-service/       # каталог книг
├── user-service/       # читатели
├── loan-service/       # выдача и возврат
├── docs/               # C4 Context, Container, Component
├── postman/            # Postman collection
├── scripts/            # curl и демонстрационный сценарий
├── screenshots/        # доказательства фактического запуска
├── docker-compose.yml
├── .env.example
└── README.md
```

## 6. Запуск с нуля

Требуются Docker Engine/Desktop и Docker Compose v2.

```bash
# 1. Создать локальный файл окружения
cp .env.example .env

# 2. Собрать образы и запустить PostgreSQL и три сервиса
docker compose up --build -d

# 3. Посмотреть состояние контейнеров
docker compose ps

# 4. Посмотреть логи
docker compose logs --tail=100 db book-service user-service loan-service
```

После первого запуска подождите, пока все три приложения закончат старт Spring Boot. Проверки:

```bash
curl http://localhost:8080/health
curl http://localhost:8081/health
curl http://localhost:8082/health
```

Ожидается JSON со статусами `ok`. Порты: Book Service — 8080, User Service — 8081, Loan Service — 8082.

Остановка без удаления данных:

```bash
docker compose down
```

Данные PostgreSQL сохраняются в именованном томе `db_data`. **Не используйте `docker compose down -v`, если хотите сохранить данные**: эта команда удалит том.

## 7. Проверка API

### Создать читателя

```bash
curl -i -X POST http://localhost:8081/users \
  -H 'Content-Type: application/json' \
  -d '{"name":"Ivan Petrov","email":"ivan.petrov@example.com"}'
```

### Создать книгу

```bash
curl -i -X POST http://localhost:8080/books \
  -H 'Content-Type: application/json' \
  -d '{"title":"The Master and Margarita","author":"Mikhail Bulgakov","isbn":"978-5-04-117800-5","year":1967,"genre":"Novel","available":true}'
```

Сохраните `id` из каждого ответа. Затем подставьте эти значения в запрос выдачи:

```bash
curl -i -X POST http://localhost:8082/loans \
  -H 'Content-Type: application/json' \
  -d '{"userId":1,"bookId":1}'
```

Проверить выдачи и вернуть книгу:

```bash
curl http://localhost:8082/loans
curl http://localhost:8082/loans/user/1
curl -i -X PUT http://localhost:8082/loans/1/return
curl http://localhost:8080/books/1
```

В запросах выше `1` — пример ID. Используйте ID, полученные при создании записей.

### Автоматическая демонстрация сценария

После запуска сервисов:

```bash
bash scripts/demo.sh
```

Скрипт создаёт читателя и книгу, оформляет выдачу, показывает недоступность книги, выполняет возврат и показывает доступность книги. При повторном запуске используйте другой email и ISBN либо очистите тестовые данные осознанно.

### Postman

Импортируйте `postman/Book-Library-Microservices.postman_collection.json` в Postman. Для запросов создания/выдачи при необходимости замените ID на значения из ответов предыдущих запросов.

## 8. Проверка сохранения данных

1. Создайте книгу и читателя.
2. Выполните `docker compose down`.
3. Снова выполните `docker compose up -d`.
4. Проверьте `GET /books` и `GET /users`.

Записи должны сохраниться благодаря `db_data`.

## 9. Архитектура C4

В `docs/` находятся отдельные схемы Context, Container и Component, PNG-экспорты и редактируемый файл `architecture.drawio`. Схемы описывают систему, контейнеры и внутренние компоненты сервисов.

## 10. Ограничения учебной реализации

- Для простоты используется один экземпляр PostgreSQL с отдельными таблицами `books`, `library_users` и `loans`; в более строгой микросервисной архитектуре сервисы обычно владеют отдельными базами.
- Внутренний endpoint изменения доступности книги не защищён аутентификацией и предназначен для вызова внутри учебной Docker-сети.
- Проверка доступности и создание выдачи реализованы последовательными HTTP-операциями, а не распределённой транзакцией. Для промышленной системы потребовались бы блокировки/идемпотентность и компенсационные операции.
- Пароль из `.env.example` предназначен только для локального учебного запуска. Для реального развертывания задайте секретный пароль и не коммитьте `.env`.

## 11. Подготовка к защите

Перед сдачей выполните запуск на чистом окружении, сохраните вывод `docker compose ps`, ответы трёх health endpoint и результат `bash scripts/demo.sh` в `screenshots/` (текстовые `.txt` файлы также подходят). Убедитесь, что схемы соответствуют фактическому коду.
