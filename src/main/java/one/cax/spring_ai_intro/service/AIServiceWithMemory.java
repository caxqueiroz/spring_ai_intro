package one.cax.spring_ai_intro.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
public class AIServiceWithMemory {

    private ChatClient chatClient;

    public AIServiceWithMemory(ChatClient.Builder chatClientBuilder) {

        ChatMemory memory = MessageWindowChatMemory.builder().build();
        this.chatClient = chatClientBuilder
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(memory).build())
                .build();

    }

    public Flux<String> answerQuestion(String question) {
        return this.chatClient.prompt()
                .user(question)
                .stream()
                .content();
    }


}
