#!/bin/bash

# Script to get song recommendations using the /recommend endpoint (streaming)
# Usage: ./recommend_songs.sh "Genre"

if [ $# -eq 0 ]; then
    echo "Usage: $0 \"Genre\""
    echo "Example: $0 \"Rock\""
    exit 1
fi

GENRE="$1"
BASE_URL="http://localhost:8080"

echo "Getting song recommendations for genre: $GENRE"
echo "---"

curl -X POST "$BASE_URL/recommend" \
  -H "Content-Type: text/plain" \
  -d "$GENRE" \
  --no-buffer

echo
