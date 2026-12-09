#!/usr/bin/env bash
set -euo pipefail
BASE=http://localhost
STAMP=$(date +%s)
U=$(curl -fsS -X POST "$BASE:8081/users" -H 'Content-Type: application/json' -d "{\"name\":\"Ivan Petrov\",\"email\":\"ivan.petrov+${STAMP}@example.com\"}")
echo "User: $U"; USER_ID=$(echo "$U"|sed -E 's/.*"id":([0-9]+).*/\1/')
B=$(curl -fsS -X POST "$BASE:8080/books" -H 'Content-Type: application/json' -d "{\"title\":\"The Master and Margarita\",\"author\":\"Mikhail Bulgakov\",\"isbn\":\"DEMO-${STAMP}\",\"year\":1967,\"genre\":\"Novel\",\"available\":true}")
echo "Book: $B"; BID=$(echo "$B"|sed -E 's/.*"id":([0-9]+).*/\1/')
L=$(curl -fsS -X POST "$BASE:8082/loans" -H 'Content-Type: application/json' -d "{\"userId\":$USER_ID,\"bookId\":$BID}")
echo "Loan: $L"; LID=$(echo "$L"|sed -E 's/.*"id":([0-9]+).*/\1/')
echo 'Book after borrow:'; curl -fsS "$BASE:8080/books/$BID"; echo
curl -fsS -X PUT "$BASE:8082/loans/$LID/return"; echo
echo 'Book after return:'; curl -fsS "$BASE:8080/books/$BID"; echo
