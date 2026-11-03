package com.saumrit.myfirstaiapp.controller;

import com.firecrawl.client.FirecrawlClient;
import com.saumrit.myfirstaiapp.rag.RandomDataLoader;

import com.saumrit.myfirstaiapp.rag.WebSearchDocumentRetriever;
import org.springframework.ai.chat.cache.semantic.SemanticCacheAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.generation.augmentation.ContextualQueryAugmenter;
import org.springframework.ai.rag.generation.augmentation.QueryAugmenter;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.template.st.StTemplateRenderer;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import com.firecrawl.models.SearchData;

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
    private final Resource completeHrPolicyLaLaCompanyForRAGAdvisor;
    private final Resource completeHrPolicyLaLaCompanyForQuestionAnswerAdvisor;
    private final FirecrawlClient firecrawlClient;
    private final SemanticCacheAdvisor semanticCacheAdvisor;


    public MyRAGController(@Qualifier("chatClientWithMemory") ChatClient chatClient,
                           @Qualifier("myQdrantRestClient") RestClient qdrantClient,
                           VectorStore vectorStore,
                           @Value("classpath:/templates/HrTemplateLaLaComanyPolicy.st") Resource leavePolicySupportTemplate,
                           RandomDataLoader randomDataLoader,
                           @Value("classpath:/static/LaLa_Company_HR_Policy.pdf") Resource completeHrPolicyLaLaCompany,
                           @Value("classpath:/templates/HrTemplateLaLaComanyPolicyNoDynamicPlaceHolder.st") Resource completeHrPolicyLaLaCompanyForRAGAdvisor,
                           @Value("classpath:/templates/HRTemplateForQuestionAnswer.st") Resource completeHrPolicyLaLaCompanyForQuestionAnswerAdvisor,
                           FirecrawlClient firecrawlClient, SemanticCacheAdvisor semanticCacheAdvisor) {
        this.chatClient = chatClient;
        this.vectorStore = vectorStore;
        this.leavePolicySupportTemplate = leavePolicySupportTemplate;
        this.qdrantClient= qdrantClient;
        this.randomDataLoader = randomDataLoader;
        this.completeHrPolicyLaLaCompany= completeHrPolicyLaLaCompany;
        this.completeHrPolicyLaLaCompanyForRAGAdvisor = completeHrPolicyLaLaCompanyForRAGAdvisor;
        this.completeHrPolicyLaLaCompanyForQuestionAnswerAdvisor = completeHrPolicyLaLaCompanyForQuestionAnswerAdvisor;
        this.firecrawlClient = firecrawlClient;
        this.semanticCacheAdvisor = semanticCacheAdvisor;
    }

    @GetMapping("/leave-policy/chat")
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

    @GetMapping("/leave-policy/apache-tikka")
    public String helpdeskChatWithApacheTikka(@RequestParam String name, @RequestParam String message){

        SearchRequest request=  SearchRequest.builder().query(message).topK(3).similarityThreshold(0.5).build();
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

    @GetMapping("/leave-policy/apache-tikka/rag-advisor")
    public String helpdeskChatWithApacheTikkaWithRagAdvisor(@RequestParam String name, @RequestParam String message){

        QueryAugmenter queryAugmenter = ContextualQueryAugmenter.builder()
                .promptTemplate(PromptTemplate.builder()
                        .resource(completeHrPolicyLaLaCompanyForRAGAdvisor)
                        .variables(Map.of("name", name))
                        .build())
                .build();

        Advisor retrievalAdvisor = RetrievalAugmentationAdvisor.builder()
                .documentRetriever(VectorStoreDocumentRetriever.builder()
                        .vectorStore(vectorStore)
                        .topK(5)
                        .similarityThreshold(0.5)
                        .build())
                .queryAugmenter(queryAugmenter)
                .build();

        return  chatClient
                .prompt()
                .advisors(retrievalAdvisor)
                .advisors(memoryAdvisorSpec ->
                        memoryAdvisorSpec.param(ChatMemory.CONVERSATION_ID, name))
                .system(promptSystemSpec -> promptSystemSpec.text("While Greeting the user, always say Good Morning"))
                .user(promptUserSpec -> promptUserSpec
                        .text(message)
                        .param("name", name))
                .call().content();
    }

    @GetMapping("/leave-policy/apache-tikka/questionAnswer-advisor")
    public String helpdeskChatWithApacheTikkaWithQuestionAnswerAdvisor(@RequestParam String name, @RequestParam String message){

        QuestionAnswerAdvisor questionAnswerAdvisor= QuestionAnswerAdvisor.builder(vectorStore)
                .searchRequest(SearchRequest.builder().query(message).topK(3).similarityThreshold(0.5).build())
                .promptTemplate(PromptTemplate.builder()
                        .resource(completeHrPolicyLaLaCompanyForQuestionAnswerAdvisor).variables(Map.of("name", name))
                        .build())
                .build();
        return  chatClient
                .prompt()
                .advisors(questionAnswerAdvisor)
                .advisors(memoryAdvisorSpec ->
                        memoryAdvisorSpec.param(ChatMemory.CONVERSATION_ID, name))
                .user(message)
                .call().content();
    }

    @PostMapping("/my-fire-crawl")
    public String searchWeb(@RequestParam String name, @RequestParam String message) {

        Advisor webRetrievalAdvisor = RetrievalAugmentationAdvisor.builder()
                .documentRetriever(WebSearchDocumentRetriever.builder()
                        .restClientBuilder(firecrawlClient)
                        .maxResults(3)
                        .build())
                .build();
        return  chatClient
                .prompt()
                .advisors(semanticCacheAdvisor)
                .advisors(webRetrievalAdvisor)
                .advisors(memoryAdvisorSpec ->
                        memoryAdvisorSpec.param(ChatMemory.CONVERSATION_ID, name))
                .user(message)
                .call().content();
    }
}
