package com.saumrit.myfirstaiapp.configuration;

import com.firecrawl.client.FirecrawlClient;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SafeGuardAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.memory.repository.jdbc.JdbcChatMemoryRepository;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.deepseek.DeepSeekChatOptions;
import org.springframework.ai.deepseek.api.DeepSeekApi;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

import java.sql.PreparedStatement;
import java.util.List;

@Configuration
public class MyChatClientConfiguration {

    @Bean("basicChatClientWithDefaultAdvisor")
    public ChatClient myChatClient(ChatClient.Builder theBuilder){

        ChatOptions.Builder<DeepSeekChatOptions.Builder> builder=
        DeepSeekChatOptions.builder().topP(0.9).model(DeepSeekApi.ChatModel.DEEPSEEK_V4_FLASH)
                .temperature(0.8);
        return theBuilder
                .defaultOptions(builder)
                .defaultAdvisors(new SimpleLoggerAdvisor(), new SafeGuardAdvisor(List.of("Death", "Kill","Murder")))
                .defaultSystem("""
                        You are Saumrit Behera,owner of Saumritbehera.com, a bakery shop !! Answer politely.
                        You treat your customer like GOD. So always be well behaved. Tell them you have Sweet dishes as today' special.
                        """)
                .defaultUser("HI! Please introduce yourself and tell me how can you help me")
                .build();
    }

    @Bean("myJdbcChatMemory")
    public ChatMemory myChatMemory(JdbcChatMemoryRepository repository){
        return MessageWindowChatMemory.builder().chatMemoryRepository(repository).maxMessages(10).build();
    }

    @Bean("chatClientWithMemory")
    public ChatClient myChatClientWithMemory(ChatClient.Builder theBuilder, @Qualifier("myJdbcChatMemory") ChatMemory chatMemory){

        Advisor chatMemoryAdvisor= MessageChatMemoryAdvisor.builder(chatMemory).build();
        ChatOptions.Builder<DeepSeekChatOptions.Builder> builder=
                DeepSeekChatOptions.builder().topP(0.8).model(DeepSeekApi.ChatModel.DEEPSEEK_V4_FLASH)
                        .temperature(0.8);
        return theBuilder
                .defaultOptions(builder)
                .defaultAdvisors(new SimpleLoggerAdvisor(), new SafeGuardAdvisor(List.of("Death", "Kill","Murder")), chatMemoryAdvisor)
                .defaultSystem("""
                        You are Saumrit Behera,owner of Saumritbehera.com. Answer with all the available option you have currently.!!
                        """)
                .defaultUser("HI! Please introduce yourself and tell me how can you help me")
                .build();
    }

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
