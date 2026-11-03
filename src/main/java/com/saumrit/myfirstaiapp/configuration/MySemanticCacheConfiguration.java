package com.saumrit.myfirstaiapp.configuration;


import io.qdrant.client.QdrantClient;
import org.springframework.ai.chat.cache.semantic.SemanticCache;
import org.springframework.ai.chat.cache.semantic.SemanticCacheAdvisor;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.ollama.OllamaEmbeddingModel;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.qdrant.QdrantVectorStore;
import org.springframework.ai.vectorstore.redis.cache.semantic.DefaultSemanticCache;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class MySemanticCacheConfiguration {

    @Bean("my-vector-store")
    public VectorStore vectorStore(EmbeddingModel embeddingModel, QdrantClient qdrantClient){
        return QdrantVectorStore.builder(qdrantClient,embeddingModel)
                .collectionName("my-cache-1")
                //.initializeSchema(true)  //check if this will always create schema whenever programme starts //TODO
                .build();
    }

    @Bean
    public SemanticCache semanticCache(@Qualifier("my-vector-store") VectorStore qdrantVectorStore) {
        // This forces the SemanticCache to use Qdrant and your Ollama model
        // (which is already linked to your QdrantVectorStore)
        return DefaultSemanticCache.builder()
                .vectorStore(qdrantVectorStore)
                //.embeddingModel(embeddingModel)
                .build();
    }

    @Bean
    public SemanticCacheAdvisor semanticCacheAdvisor(SemanticCache cache) {
        return SemanticCacheAdvisor.builder()
                .cache(cache)
                .build();
    }



}
