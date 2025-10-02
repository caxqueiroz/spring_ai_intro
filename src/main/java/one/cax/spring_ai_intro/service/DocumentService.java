package one.cax.spring_ai_intro.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import one.cax.spring_ai_intro.model.DocumentEntity;
import one.cax.spring_ai_intro.repository.DocumentRepository;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.mistralai.ocr.MistralOcrApi;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final MistralOcrApi mistralOcrApi;
    private final ChatClient classificationChatClient;
    private final ChatClient nerChatClient;
    private final ObjectMapper objectMapper;
    private final ResourceLoader resourceLoader;
    
    private final PromptTemplate classificationPromptTemplate;
    private final PromptTemplate nerPromptTemplate;

    public DocumentService(DocumentRepository documentRepository,
                          MistralOcrApi mistralOcrApi,
                          @Qualifier("classificationChatClient") ChatClient classificationChatClient,
                          @Qualifier("nerChatClient") ChatClient nerChatClient,
                          ObjectMapper objectMapper,
                          ResourceLoader resourceLoader) throws IOException {
        this.documentRepository = documentRepository;
        this.mistralOcrApi = mistralOcrApi;
        this.classificationChatClient = classificationChatClient;
        this.nerChatClient = nerChatClient;
        this.objectMapper = objectMapper;
        this.resourceLoader = resourceLoader;
        
        // Load prompt templates from resources
        this.classificationPromptTemplate = new PromptTemplate(loadPrompt("classpath:prompts/classification.prompt"));
        this.nerPromptTemplate = new PromptTemplate(loadPrompt("classpath:prompts/ner.prompt"));
    }
    
    private String loadPrompt(String path) throws IOException {
        Resource resource = resourceLoader.getResource(path);
        return resource.getContentAsString(StandardCharsets.UTF_8);
    }

    public DocumentEntity processPdfDocument(MultipartFile file) throws IOException {
        // Step 1: Convert PDF to images and perform OCR
        List<String> extractedTexts = performOcrOnPdf(file);
        String combinedText = String.join("\n\n--- PAGE BREAK ---\n\n", extractedTexts);

        // Step 2: Classify pages and extract entities
        UUID documentId = UUID.randomUUID();
        List<DocumentEntity.ClassifiedPage> classifiedPages = classifyPages(documentId.toString(), extractedTexts);
        List<DocumentEntity.ExtractedEntity> extractedEntities = extractEntities(documentId.toString(), extractedTexts);

        // Step 3: Create and save document entity using modern Lombok builder pattern
        DocumentEntity document = DocumentEntity.builder()
                .extractedText(combinedText)
                .classifiedPages(classifiedPages)
                .extractedEntities(extractedEntities)
                .build();
        return documentRepository.save(document);
    }

    private List<String> performOcrOnPdf(MultipartFile file) throws IOException {
        List<String> extractedTexts = new ArrayList<>();
        
        try (PDDocument document = Loader.loadPDF(file.getBytes())) {
            PDFRenderer pdfRenderer = new PDFRenderer(document);
            
            for (int page = 0; page < document.getNumberOfPages(); page++) {
                // Convert PDF page to image
                BufferedImage bufferedImage = pdfRenderer.renderImageWithDPI(page, 300, ImageType.RGB);
                
                // Convert BufferedImage to byte array
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                ImageIO.write(bufferedImage, "PNG", baos);
                byte[] imageBytes = baos.toByteArray();
                
                // Perform OCR using Mistral OCR API (dedicated OCR endpoint)
                // Create OCR request with base64 encoded image
                String base64Image = "data:image/png;base64," + 
                    java.util.Base64.getEncoder().encodeToString(imageBytes);
                
                var imageUrlChunk = new MistralOcrApi.OCRRequest.ImageURLChunk(base64Image);
                
                var ocrRequest = new MistralOcrApi.OCRRequest(
                    "mistral-ocr-latest",
                    imageUrlChunk
                );
                
                var ocrResponseEntity = mistralOcrApi.ocr(ocrRequest);
                MistralOcrApi.OCRResponse ocrResponse = ocrResponseEntity.getBody();
                
                // Extract text from all pages in the response (should be just one page per image)
                String extractedText = ocrResponse.pages().stream()
                    .map(MistralOcrApi.OCRPage::markdown)
                    .collect(java.util.stream.Collectors.joining("\n"));
                
                extractedTexts.add(extractedText);
            }
        }
        
        return extractedTexts;
    }

    private List<DocumentEntity.ClassifiedPage> classifyPages(String documentId, List<String> extractedTexts) {
        List<DocumentEntity.ClassifiedPage> classifiedPages = new ArrayList<>();
        
        for (int i = 0; i < extractedTexts.size(); i++) {
            String pageText = extractedTexts.get(i);
            String pageNumber = String.valueOf(i + 1);
            
            Map<String, Object> classificationParams = Map.of(
                "documentId", documentId,
                "pageNumber", pageNumber,
                "pageText", pageText
            );
            
            try {
                String classificationResult = classificationChatClient.prompt()
                    .user(classificationPromptTemplate.render(classificationParams))
                    .call()
                    .content();
                
                // Clean the JSON response to remove any markdown formatting
                String cleanedClassificationResult = cleanJsonResponse(classificationResult);
                
                DocumentEntity.ClassifiedPage classifiedPage = objectMapper.readValue(
                    cleanedClassificationResult, DocumentEntity.ClassifiedPage.class);
                classifiedPages.add(classifiedPage);
                
            } catch (Exception e) {
                // Fallback classification if JSON parsing fails
                DocumentEntity.ClassifiedPage fallbackPage = new DocumentEntity.ClassifiedPage(
                    documentId, pageNumber, "unknown", "0.0");
                classifiedPages.add(fallbackPage);
            }
        }
        
        return classifiedPages;
    }

    private List<DocumentEntity.ExtractedEntity> extractEntities(String documentId, List<String> extractedTexts) {
        List<DocumentEntity.ExtractedEntity> allEntities = new ArrayList<>();
        
        for (int i = 0; i < extractedTexts.size(); i++) {
            String pageText = extractedTexts.get(i);
            String pageNumber = String.valueOf(i + 1);
            
            Map<String, Object> nerParams = Map.of(
                "documentId", documentId,
                "pageNumber", pageNumber,
                "pageText", pageText
            );
            
            try {
                String nerResult = nerChatClient.prompt()
                    .user(nerPromptTemplate.render(nerParams))
                    .call()
                    .content();
                
                // Clean the JSON response to remove any markdown formatting
                String cleanedNerResult = cleanJsonResponse(nerResult);
                
                List<DocumentEntity.ExtractedEntity> pageEntities = objectMapper.readValue(
                    cleanedNerResult, new TypeReference<List<DocumentEntity.ExtractedEntity>>() {});
                allEntities.addAll(pageEntities);
                
            } catch (Exception e) {
                // Continue processing even if NER fails for this page
                System.err.println("Failed to extract entities from page " + pageNumber + ": " + e.getMessage());
            }
        }
        
        return allEntities;
    }

    public DocumentEntity getDocument(UUID id) {
        return documentRepository.findById(id).orElse(null);
    }

    public List<DocumentEntity> getAllDocuments() {
        return documentRepository.findAll();
    }
    
    /**
     * Utility method to clean JSON responses that may be wrapped in markdown code blocks
     * Removes ```json and ``` markers that OpenAI sometimes adds to responses
     */
    private String cleanJsonResponse(String response) {
        if (response == null) {
            return null;
        }
        
        String cleaned = response.trim();
        
        // Remove markdown code block markers
        if (cleaned.startsWith("```json")) {
            cleaned = cleaned.substring(7);
        } else if (cleaned.startsWith("```")) {
            cleaned = cleaned.substring(3);
        }
        
        if (cleaned.endsWith("```")) {
            cleaned = cleaned.substring(0, cleaned.length() - 3);
        }
        
        return cleaned.trim();
    }
}
