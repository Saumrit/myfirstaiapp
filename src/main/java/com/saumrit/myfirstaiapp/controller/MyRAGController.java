package com.saumrit.myfirstaiapp.controller;

import com.saumrit.myfirstaiapp.rag.RandomDataLoader;
import io.qdrant.client.QdrantClient;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@RestController
@RequestMapping("/rag")
public class MyRAGController {

    private final ChatClient chatClient;
    private final VectorStore vectorStore;
    private final Resource leavePolicySupportTemplate;
    private final RestClient qdrantClient;
    private final RandomDataLoader randomDataLoader;
    private final Resource completeHrPolicyLaLaCompany;

    public MyRAGController(@Qualifier("chatClientWithMemory") ChatClient chatClient,
                           @Qualifier("myQdrantRestClient") RestClient qdrantClient,
                           VectorStore vectorStore,
                           @Value("classpath:/templates/HrTemplateLaLaComanyPolicy.st") Resource leavePolicySupportTemplate,
                           RandomDataLoader randomDataLoader,
                           @Value("classpath:/static/LaLa_Company_HR_Policy.pdf") Resource completeHrPolicyLaLaCompany) {
        this.chatClient = chatClient;
        this.vectorStore = vectorStore;
        this.leavePolicySupportTemplate = leavePolicySupportTemplate;
        this.qdrantClient= qdrantClient;
        this.randomDataLoader = randomDataLoader;
        this.completeHrPolicyLaLaCompany= completeHrPolicyLaLaCompany;
    }

    @GetMapping("/leavePolicy/chat")
    public String helpdeskChatWithPromptTemplate(@RequestParam String name, @RequestParam String message){

        SearchRequest request=  SearchRequest.builder().query(message).topK(5).similarityThreshold(0.5).build();
        String resultsFromVectorDB= vectorStore.similaritySearch(request)
                .stream().map(Document::getText)
                .collect(Collectors.joining(System.lineSeparator()));
        return  chatClient
                .prompt()
                .system(promptUserSpec ->
                        promptUserSpec.text(leavePolicySupportTemplate)
                                .param("DOCUMENT",resultsFromVectorDB)
                                .param("name", name))
                .advisors(memoryAdvisorSpec ->
                        memoryAdvisorSpec.param(ChatMemory.CONVERSATION_ID, name))
                .user(message)
                .call().content();
    }

    @DeleteMapping("/vector-store/{collectionName}")
    public ResponseEntity<Void> clearVectorDB(@PathVariable("collectionName") String collectionName) {
        qdrantClient.post()
                .uri("/collections/{collection}/points/delete?wait=true", collectionName)
                .body(Map.of("filter", Map.of()))
                .retrieve()
                .toBodilessEntity();

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/vector-store/load")
    public ResponseEntity<Void> loadRandomData() {
        randomDataLoader.loadSentenceIntoVectorStore();
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/vector-store/load/apache-tikka")
    public ResponseEntity<Void> loadApacheTikkaDocuments() {
        randomDataLoader.loadDocumentsV2(completeHrPolicyLaLaCompany);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/leavePolicy/apache-tikka")
    public String helpdeskChatWithApacheTikka(@RequestParam String name, @RequestParam String message){

        SearchRequest request=  SearchRequest.builder().query(message).topK(6).similarityThreshold(0.5).build();
        String resultsFromVectorDB= vectorStore.similaritySearch(request)
                .stream().map(Document::getText)
                .collect(Collectors.joining(System.lineSeparator()));
        return  chatClient
                .prompt()
                .system(promptUserSpec ->
                        promptUserSpec.text(leavePolicySupportTemplate)
                                .param("DOCUMENT",resultsFromVectorDB)
                                .param("name", name))
                .advisors(memoryAdvisorSpec ->
                        memoryAdvisorSpec.param(ChatMemory.CONVERSATION_ID, name))
                .user(message)
                .call().content();
    }
}
