#!/bin/bash

# Upload PDF document for OCR and entity extraction
# Usage: ./upload_pdf.sh [path_to_pdf]

# Default to test_document.pdf if no argument provided
PDF_FILE="${1:-../test_document.pdf}"

# Check if file exists
if [ ! -f "$PDF_FILE" ]; then
    echo "Error: File '$PDF_FILE' not found!"
    echo "Usage: $0 [path_to_pdf]"
    exit 1
fi

echo "Uploading PDF: $PDF_FILE"
echo "---"

curl -X POST http://localhost:13001/upload-pdf \
  -H "Content-Type: multipart/form-data" \
  -F "file=@$PDF_FILE" \
  | jq '.'

echo ""
echo "---"
echo "Upload complete!"
