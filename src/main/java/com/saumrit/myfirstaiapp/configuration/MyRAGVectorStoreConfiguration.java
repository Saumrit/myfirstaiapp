package com.saumrit.myfirstaiapp.configuration;

import com.firecrawl.client.FirecrawlClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class MyRAGVectorStoreConfiguration {


    @Bean("myQdrantRestClient")
    public RestClient restClientForQdrant(RestClient.Builder builder){
        return builder.baseUrl("http://localhost:6333").build();
    }

    @Bean
    public FirecrawlClient firecrawlClient(@Value("${firecrawl.api-key}") String fireCrawlApiKey){
        return FirecrawlClient.builder()
                .apiKey(fireCrawlApiKey)
                .build();
    }
}
