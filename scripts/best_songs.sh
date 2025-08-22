#!/bin/bash

# Script to get the best songs for a genre using the /bestsongs endpoint
# Usage: ./best_songs.sh "Genre" [count]

if [ $# -eq 0 ]; then
    echo "Usage: $0 \"Genre\" [count]"
    echo "Example: $0 \"Bossa Nova\" 10"
    exit 1
fi

GENRE="$1"
COUNT="${2:-5}"  # Default to 5 if not specified
BASE_URL="http://localhost:8080"

echo "Getting top $COUNT songs for genre: $GENRE"
echo "---"

curl -X POST "$BASE_URL/bestsongs?best=$COUNT" \
  -H "Content-Type: text/plain" \
  -d "$GENRE" | jq '.'

echo
