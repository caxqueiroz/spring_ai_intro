#!/bin/bash

# Script to process an image and extract table data using the /process-image endpoint
# Usage: ./process_image.sh "https://example.com/image.png"

if [ $# -eq 0 ]; then
    echo "Usage: $0 \"https://image-url-here\""
    echo "Example: $0 \"https://www.wmaccess.com/downloads/sample-invoice.pdf\""
    exit 1
fi

IMAGE_URL="$1"
BASE_URL="http://localhost:8080"

echo "Processing image: $IMAGE_URL"
echo "Extracting table data to JSON format..."
echo "---"

curl -X POST "$BASE_URL/process-image" \
  -H "Content-Type: text/plain" \
  -d "$IMAGE_URL" | jq '.'

echo
