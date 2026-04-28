# RAG Knowledge Hub

Runnable RAG-style knowledge app that saves notes, searches relevant snippets, and returns an answer with citations.

## Run

```bash
mvn spring-boot:run
```

Open `http://localhost:8080`.

## Tech Stack

- Java 21
- Spring Boot 3.5.x
- Spring Web and Bean Validation
- In-memory document chunks for the first version

## What I Am Learning

- Retrieval before generation.
- Citation-driven answers.
- How to evolve a prototype toward Spring AI and pgvector.

## APIs

- `GET /api/documents`
- `POST /api/documents`
- `POST /api/ask`
