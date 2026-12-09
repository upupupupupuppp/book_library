#!/usr/bin/env bash
set -euo pipefail
curl -i -X POST http://localhost:8081/users -H 'Content-Type: application/json' -d '{"name":"Anna","email":"anna@example.com"}'
curl -i -X POST http://localhost:8080/books -H 'Content-Type: application/json' -d '{"title":"Crime and Punishment","author":"Fyodor Dostoevsky","isbn":"978-5-389-01234-5","year":1866,"genre":"Novel","available":true}'
curl -i -X POST http://localhost:8082/loans -H 'Content-Type: application/json' -d '{"userId":1,"bookId":1}'
curl -i http://localhost:8082/loans
curl -i -X PUT http://localhost:8082/loans/1/return
