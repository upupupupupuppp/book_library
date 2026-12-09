# API Reference

## Book Service — `http://localhost:8080`
- `GET /health`
- `GET /books`
- `GET /books/{id}`
- `POST /books` — JSON: `title`, `author`, `isbn`, optional `year`, `genre`, `available`
- `PUT /books/{id}` — same JSON fields
- `DELETE /books/{id}`
- `PUT /internal/books/{id}/availability` — internal JSON: `{"available": false}`

## User Service — `http://localhost:8081`
- `GET /health`
- `GET /users`
- `GET /users/{id}`
- `POST /users` — JSON: `{"name":"Ivan Petrov","email":"ivan@example.com"}`
- `PUT /users/{id}`
- `DELETE /users/{id}`

## Loan Service — `http://localhost:8082`
- `GET /health`
- `GET /loans`
- `GET /loans/{id}`
- `GET /loans/user/{userId}`
- `POST /loans` — JSON: `{"userId":1,"bookId":1}`
- `PUT /loans/{id}/return`
