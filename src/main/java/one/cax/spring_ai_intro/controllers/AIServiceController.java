package one.cax.spring_ai_intro.controllers;

import one.cax.spring_ai_intro.AIService;
import one.cax.spring_ai_intro.service.AIServiceWithMemory;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;
import one.cax.spring_ai_intro.service.DocumentService;
import one.cax.spring_ai_intro.model.DocumentEntity;

import java.util.List;
import java.util.UUID;

@RestController
public class AIServiceController {
    
    private final AIService aiService;

    private final AIServiceWithMemory aiServiceWithMemory;
    
    private final DocumentService documentService;
    
    public AIServiceController(AIService aiService, AIServiceWithMemory aiServiceWithMemory, DocumentService documentService) {
        this.aiService = aiService;
        this.aiServiceWithMemory = aiServiceWithMemory;
        this.documentService = documentService;
    }
    
    @PostMapping("/ask")
    public String askQuestion(@RequestBody String question) {
        return aiService.answerQuestion(question);
    }

    @GetMapping("/songs")
    public String findBestSongs() {
        return aiService.findBestSongs();
    }
    
    @PostMapping(value = "/ask/stream", produces = MediaType.TEXT_PLAIN_VALUE)
    public Flux<String> askQuestionStream(@RequestBody String question) {
        return aiService.answerQuestionStreamWitLogs(question);
    }

    @PostMapping(value = "/recommend", produces = MediaType.TEXT_PLAIN_VALUE)
    public Flux<String> recommendSongs(@RequestBody String genre) {
        return aiService.recommendSongs(genre);
    }

    @PostMapping(value = "/bestsong", produces = MediaType.APPLICATION_JSON_VALUE)
    public AIService.Song findBestSong(@RequestBody String genre) {
        return aiService.findBestSong(genre);
    }

    @PostMapping(value = "/bestsongs", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<AIService.Song> findBestSongs(@RequestBody String genre, @RequestParam int best) {
        return aiService.findBestSongs(genre, best);
    }

    @PostMapping(value = "/process-image", produces = MediaType.APPLICATION_JSON_VALUE)
    public String processImage(@RequestBody String imageUrl) {
        return aiService.processImage(imageUrl);
    }

    @PostMapping(value = "/upload-pdf", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public DocumentEntity uploadPdf(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                throw new IllegalArgumentException("File is empty");
            }
            
            if (!"application/pdf".equals(file.getContentType())) {
                throw new IllegalArgumentException("File must be a PDF");
            }
            
            return documentService.processPdfDocument(file);
        } catch (Exception e) {
            throw new RuntimeException("Error processing PDF: " + e.getMessage(), e);
        }
    }

    @GetMapping(value = "/documents/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public DocumentEntity getDocument(@PathVariable UUID id) {
        DocumentEntity document = documentService.getDocument(id);
        if (document == null) {
            throw new RuntimeException("Document not found with id: " + id);
        }
        return document;
    }

    @GetMapping(value = "/documents", produces = MediaType.APPLICATION_JSON_VALUE)
    public List<DocumentEntity> getAllDocuments() {
        return documentService.getAllDocuments();
    }
}