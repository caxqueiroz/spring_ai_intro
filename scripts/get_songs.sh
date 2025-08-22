#!/bin/bash

# Script to get best songs of the 90s using the /songs endpoint
# Usage: ./get_songs.sh

BASE_URL="http://localhost:8080"

echo "Getting best songs of the 90s..."
echo "---"

curl -X GET "$BASE_URL/songs"

echo
