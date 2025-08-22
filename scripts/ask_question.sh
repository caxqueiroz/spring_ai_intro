#!/bin/bash

# Script to ask a question using the /ask endpoint
# Usage: ./ask_question.sh "Your question here"

if [ $# -eq 0 ]; then
    echo "Usage: $0 \"Your question here\""
    exit 1
fi

QUESTION="$1"
BASE_URL="http://localhost:8080"

echo "Asking question: $QUESTION"
echo "---"

curl -X POST "$BASE_URL/ask" \
  -H "Content-Type: text/plain" \
  -d "$QUESTION"

echo
