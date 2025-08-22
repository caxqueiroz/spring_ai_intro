# Spring AI API Test Scripts

This directory contains bash scripts to test all the Spring AI endpoints.

## Available Scripts

### 1. `ask_question.sh` - Ask a Question
```bash
./scripts/ask_question.sh "What is artificial intelligence?"
```

### 2. `ask_question_stream.sh` - Ask a Question (Streaming)
```bash
./scripts/ask_question_stream.sh "Explain machine learning"
```

### 3. `get_songs.sh` - Get Best Songs of the 90s
```bash
./scripts/get_songs.sh
```

### 4. `recommend_songs.sh` - Get Song Recommendations (Streaming)
```bash
./scripts/recommend_songs.sh "Rock"
./scripts/recommend_songs.sh "Jazz"
```

### 5. `best_song.sh` - Get Single Best Song for Genre
```bash
./scripts/best_song.sh "Blues"
./scripts/best_song.sh "Classical"
```

### 6. `best_songs.sh` - Get Multiple Best Songs for Genre
```bash
./scripts/best_songs.sh "Bossa Nova" 10
./scripts/best_songs.sh "Hip Hop" 5
```

### 7. `process_image.sh` - Extract Table Data from Images
```bash
./scripts/process_image.sh "https://example.com/invoice.png"
./scripts/process_image.sh "https://www.wmaccess.com/downloads/sample-invoice.pdf"
```

## Prerequisites

- Spring Boot application running on `localhost:8080`
- `jq` installed for JSON formatting (used in `best_song.sh` and `best_songs.sh`)
- `curl` available

## Notes

- All scripts are executable (`chmod +x` has been applied)
- Streaming endpoints use `--no-buffer` for real-time output
- JSON responses are automatically formatted with `jq`
- Default count for `best_songs.sh` is 5 if not specified
