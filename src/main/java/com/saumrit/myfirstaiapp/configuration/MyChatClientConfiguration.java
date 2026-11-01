package com.saumrit.myfirstaiapp.configuration;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SafeGuardAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.deepseek.DeepSeekChatOptions;
import org.springframework.ai.deepseek.api.DeepSeekApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class MyChatClientConfiguration {

    @Bean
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
}
