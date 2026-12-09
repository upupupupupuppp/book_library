# loan-service

Выдача и возврат книг; обращается к User Service и Book Service по HTTP.

- Порт: `8082`
- Стек: Java 17, Spring Boot 3.2.5, Spring Web, Spring Data JPA, PostgreSQL 16.
- Сборка: `mvn package` из папки сервиса.
- Контейнер: `Dockerfile` в этой папке.

Сервис запускается из корня проекта командой `docker compose up --build -d`. Подробные инструкции и полный пользовательский сценарий находятся в корневом `README.md`.
