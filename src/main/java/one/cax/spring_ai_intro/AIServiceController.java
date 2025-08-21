package one.cax.spring_ai_intro;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;
import reactor.core.publisher.Flux;

@RestController
public class AIServiceController {
    
    private final AIService aiService;
    
    public AIServiceController(AIService aiService) {
        this.aiService = aiService;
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
        return aiService.answerQuestionStream(question);
    }
}
