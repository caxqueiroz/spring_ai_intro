package one.cax.spring_ai_intro;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
public class AIService {

    private final ChatClient chatClient;

    public AIService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    public String findBestSongs(){
        return this.chatClient.prompt()
                .user("What were the best songs of the 90s?")
                .call()
                .content();
    }
    
    public String answerQuestion(String question) {
        return this.chatClient.prompt()
                .user(question)
                .call()
                .content();
    }
    
    public Flux<String> answerQuestionStream(String question) {
        return this.chatClient.prompt()
                .user(question)
                .stream()
                .content();
    }

}
