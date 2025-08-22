package one.cax.spring_ai_intro;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;
import reactor.core.publisher.Flux;

import java.util.List;

@RestController
public class AIServiceController {
    
    private final AIService aiService;

    private final AIServiceWithMemory aiServiceWithMemory;
    
    public AIServiceController(AIService aiService, AIServiceWithMemory aiServiceWithMemory) {
        this.aiService = aiService;
        this.aiServiceWithMemory = aiServiceWithMemory;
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
}