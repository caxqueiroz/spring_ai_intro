#!/bin/bash

# Script to get the best song for a genre using the /bestsong endpoint
# Usage: ./best_song.sh "Genre"

if [ $# -eq 0 ]; then
    echo "Usage: $0 \"Genre\""
    echo "Example: $0 \"Jazz\""
    exit 1
fi

GENRE="$1"
BASE_URL="http://localhost:8080"

echo "Getting best song for genre: $GENRE"
echo "---"

curl -X POST "$BASE_URL/bestsong" \
  -H "Content-Type: text/plain" \
  -d "$GENRE" | jq '.'

echo
