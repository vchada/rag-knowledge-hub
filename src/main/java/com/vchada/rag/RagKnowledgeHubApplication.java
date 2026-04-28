package com.vchada.rag;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@SpringBootApplication
public class RagKnowledgeHubApplication {
    public static void main(String[] args) {
        SpringApplication.run(RagKnowledgeHubApplication.class, args);
    }
}

@RestController
@RequestMapping("/api")
class RagController {
    private final List<DocumentChunk> chunks = new ArrayList<>(List.of(
            new DocumentChunk("spring", "Spring Boot helps create production-grade Java services quickly."),
            new DocumentChunk("rag", "RAG retrieves relevant context before generating an answer.")
    ));

    @GetMapping("/documents")
    List<DocumentChunk> documents() {
        return chunks;
    }

    @PostMapping("/documents")
    DocumentChunk add(@Valid @RequestBody DocumentRequest request) {
        DocumentChunk chunk = new DocumentChunk(request.title(), request.content());
        chunks.add(chunk);
        return chunk;
    }

    @PostMapping("/ask")
    Answer ask(@Valid @RequestBody QuestionRequest request) {
        String question = request.question().toLowerCase();
        List<DocumentChunk> matches = chunks.stream()
                .sorted(Comparator.comparingInt(chunk -> score(question, chunk.content())).reversed())
                .limit(2)
                .toList();
        String answer = "Based on the saved notes: " + matches.getFirst().content();
        return new Answer(answer, matches);
    }

    private int score(String question, String content) {
        int score = 0;
        for (String token : question.split("\\s+")) {
            if (content.toLowerCase().contains(token)) {
                score++;
            }
        }
        return score;
    }

    record DocumentChunk(String id, String title, String content) {
        DocumentChunk(String title, String content) {
            this(UUID.randomUUID().toString(), title, content);
        }
    }

    record DocumentRequest(@NotBlank String title, @NotBlank String content) {
    }

    record QuestionRequest(@NotBlank String question) {
    }

    record Answer(String answer, List<DocumentChunk> citations) {
    }
}
