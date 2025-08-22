package one.cax.spring_ai_intro;


import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.client.RestTemplate;
import reactor.core.publisher.Flux;

import java.util.List;

@Service
public class AIService {

    @Value("${image.url:https://www.wmaccess.com/downloads/sample-invoice.pdf}")
    private String imageUrl;

    private final ChatClient chatClient;
    private final RestTemplate restTemplate;

    public AIService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
        this.restTemplate = new RestTemplate();
    }

    public String processImage(String imageUrl) {
        try {
            // Download the file content as byte array
            byte[] fileContent = restTemplate.getForObject(imageUrl, byte[].class);
            
            if (fileContent == null) {
                throw new RuntimeException("Failed to download file from URL: " + imageUrl);
            }
            
            // Determine MIME type based on URL extension or default to image
            String mimeType = determineMimeType(imageUrl);
            
            return this.chatClient.prompt()
                    .user(userSpect -> userSpect
                            .text("Extract all the data from the table into a valid JSON format. Return only the JSON, no additional text or explanation.")
                            .media(MimeTypeUtils.parseMimeType(mimeType), new ByteArrayResource(fileContent)))
                    .call()
                    .content();
        } catch (Exception e) {
            throw new RuntimeException("Error processing image: " + e.getMessage(), e);
        }
    }
    
    private String determineMimeType(String url) {
        String lowerUrl = url.toLowerCase();
        if (lowerUrl.endsWith(".png")) return "image/png";
        if (lowerUrl.endsWith(".jpg") || lowerUrl.endsWith(".jpeg")) return "image/jpeg";
        if (lowerUrl.endsWith(".gif")) return "image/gif";
        if (lowerUrl.endsWith(".webp")) return "image/webp";
        if (lowerUrl.endsWith(".pdf")) return "application/pdf";
        // Default to PNG for images
        return "image/png";
    }

    public String findBestSongs(){
        return this.chatClient.prompt()
                .user("What were the best songs of the 90s?")
                .call()
                .content();
    }

    public Flux<String> recommendSongs(String genre){
      return this.chatClient.prompt()
              .user(userSpect -> userSpect
                      .text("Recommend to me some songs in the genre {genre} ")
                      .param("genre", genre))
              .stream()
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

    public Flux<String> answerQuestionStreamWitLogs(String question) {
        return this.chatClient.prompt()
                .advisors(new SimpleLoggerAdvisor())
                .user(question)
                .stream()
                .content();
    }

    public Song findBestSong(String genre){
        return this.chatClient.prompt()
                .advisors(new SimpleLoggerAdvisor())
                .user(userSpect -> userSpect
                .text("What is the best song in the genre {genre} ")
                .param("genre", genre))
                .call()
                .entity(Song.class);
    }

    public List<Song> findBestSongs(String genre, int best){
        return this.chatClient.prompt()
                .advisors(new SimpleLoggerAdvisor())
                .user(userSpect -> userSpect
                        .text("What is the best {best} songs in the genre {genre} ")
                        .param("best", best)
                        .param("genre", genre))
                .call()
                .entity(new ParameterizedTypeReference<>() {});
    }

    public record Song(String title, String artist){} //class Song

}
