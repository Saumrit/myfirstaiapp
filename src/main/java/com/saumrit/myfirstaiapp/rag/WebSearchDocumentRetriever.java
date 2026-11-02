package com.saumrit.myfirstaiapp.rag;

import com.firecrawl.client.FirecrawlClient;
import com.firecrawl.models.SearchData;
import com.firecrawl.models.SearchOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.retrieval.search.DocumentRetriever;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;
import org.springframework.web.client.RestClient;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;


import java.util.ArrayList;
import java.util.List;
import java.util.Map;

//@Component
public class WebSearchDocumentRetriever implements DocumentRetriever {

    private static final Logger logger = LoggerFactory.getLogger(WebSearchDocumentRetriever.class);

    private final FirecrawlClient firecrawlClient;
    private final int resultLimit;

    public WebSearchDocumentRetriever(FirecrawlClient firecrawlClient,int resultLimit) {
        this.firecrawlClient = firecrawlClient;
        this.resultLimit= resultLimit;
    }


    @Override
    public List<Document> retrieve(Query query) {
        logger.info("Processing query: {}", query.text());
        Assert.notNull(query, "query cannot be null");

        String q = query.text();
        Assert.hasText(q, "query.text() cannot be empty");

        SearchOptions options = SearchOptions.builder()
                .limit(5)
                .build();
        SearchData results = firecrawlClient.search(query.text(), options);
        List<Map<String, Object>> webResults = results.getWeb();

        List<Document> docs = new ArrayList<>();

        try {
            if (webResults != null) {
                for (Map<String, Object> page : webResults) {
                    // Extract content using the Maven Central String keys
                    String markdownContent = (String) page.getOrDefault("description", "");

                    if (!markdownContent.isEmpty()) {
                        // Create a Spring AI Document container with embedded metadata
                        Document doc = Document.builder()
                                .text((String) page.getOrDefault("description", ""))
                                .metadata("title", (String) page.getOrDefault("title", "Untitled Source"))
                                .metadata("url", (String) page.getOrDefault("url", ""))
                                //.score(hit.score())
                                .build();
                        docs.add(doc);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Firecrawl retrieval failed: " + e.getMessage());
        }
        return docs;

//        MyFireCrawlResponsePayload response = firecrawlClient.search(q)
//                .getWeb()
//                .body(new MyFireCrawlRequestPayload(q, "advanced", resultLimit))
//                .retrieve()
//                .body(MyFireCrawlResponsePayload.class);
//
//        if (response == null || CollectionUtils.isEmpty(response.results())) {
//            return List.of();
//        }
//
//
//        for (MyFireCrawlResponsePayload.Hit hit : response.results()) {
//            // Map each Tavily hit into a Spring AI Document with metadata and score.
//            Document doc = Document.builder()
//                    .text(hit.content())
//                    .metadata("title", hit.title())
//                    .metadata("url", hit.url())
//                    .score(hit.score())
//                    .build();
//            docs.add(doc);
//        }

    }

//    @JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
//    record MyFireCrawlRequestPayload(String query,  @JsonProperty("max_results") int maxResults) {}
//
//    record MyFireCrawlResponsePayload(List<Hit> results) {
//        record Hit(String title, String url, String content) {}
//    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private FirecrawlClient clientBuilder;
        private int resultLimit = 3;

        private Builder() {}

        public Builder restClientBuilder(FirecrawlClient clientBuilder) {
            this.clientBuilder = clientBuilder;
            return this;
        }

        public Builder maxResults(int maxResults) {
            if (maxResults <= 0) {
                throw new IllegalArgumentException("maxResults must be greater than 0");
            }
            this.resultLimit = maxResults;
            return this;
        }

        public WebSearchDocumentRetriever build() {
            return new WebSearchDocumentRetriever(clientBuilder, resultLimit);
        }
    }
}
