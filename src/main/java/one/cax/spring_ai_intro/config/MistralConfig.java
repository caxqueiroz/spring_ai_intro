package one.cax.spring_ai_intro.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.mistralai.MistralAiChatModel;
import org.springframework.ai.mistralai.MistralAiChatOptions;
import org.springframework.ai.mistralai.ocr.MistralOcrApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class MistralConfig {

    @Bean
    public MistralOcrApi mistralOcrApi(
            @Value("${spring.ai.mistralai.api-key}") String apiKey,
            @Value("${spring.ai.mistralai.base-url:https://api.mistral.ai}") String baseUrl,
            RestClient.Builder restClientBuilder) {
        return new MistralOcrApi(baseUrl, apiKey, restClientBuilder);
    }

    @Bean("classificationChatClient")
    public ChatClient classificationChatClient(MistralAiChatModel mistralAiChatModel) {
        return ChatClient.builder(mistralAiChatModel)
            .defaultOptions(MistralAiChatOptions.builder()
                .model("mistral-large-2411")
                .temperature(0.1)
                .build())
            .build();
    }

    @Bean("nerChatClient")
    public ChatClient nerChatClient(MistralAiChatModel mistralAiChatModel) {
        return ChatClient.builder(mistralAiChatModel)
            .defaultOptions(MistralAiChatOptions.builder()
                .model("mistral-large-latest")
                .temperature(0.1)
                .build())
            .build();
    }
}
