package one.cax.spring_ai_intro.model;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.type.SqlTypes;

import java.util.List;
import java.util.UUID;


@Entity
@Table(name = "documents")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentEntity {
    
    @Id
    @UuidGenerator
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;
    
    @Column(name = "extracted_text", columnDefinition = "TEXT")
    private String extractedText;
    
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "classified_pages", columnDefinition = "JSONB")
    private List<ClassifiedPage> classifiedPages;
    
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "extracted_entities", columnDefinition = "JSONB")
    private List<ExtractedEntity> extractedEntities;
    
    // Inner classes for JSON structure
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ClassifiedPage {
        @JsonProperty("document_id")
        private String documentId;
        
        @JsonProperty("page_number")
        private String pageNumber;
        
        @JsonProperty("type")
        private String type;
        
        @JsonProperty("confidence")
        private String confidence;
    }
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ExtractedEntity {
        @JsonProperty("document_id")
        private String documentId;
        
        @JsonProperty("page_number")
        private String pageNumber;
        
        @JsonProperty("entity_name")
        private String entityName;
        
        @JsonProperty("entity_value")
        private String entityValue;
        
        @JsonProperty("confidence")
        private String confidence;
    }
}
