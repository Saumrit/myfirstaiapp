package com.saumrit.myfirstaiapp.advisors;

import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.model.ChatResponse;

public class MyTokenTrackingAdvisor implements CallAdvisor {

    public static final Logger LOGGER = LoggerFactory.getLogger(MyTokenTrackingAdvisor.class);
    @Override
    public ChatClientResponse adviseCall(ChatClientRequest chatClientRequest, CallAdvisorChain callAdvisorChain) {
        ChatClientResponse chatClientResponse = callAdvisorChain.nextCall(chatClientRequest);
        ChatResponse response= chatClientResponse.chatResponse();
        if (null != response.getMetadata()){
            LOGGER.debug("Total  numbers of tokens used for my prompt is {}",String.valueOf(response.getMetadata().getUsage().getPromptTokens()));
            LOGGER.debug("Total  numbers of tokens used for LLM Response is  {}",String.valueOf(response.getMetadata().getUsage().getCompletionTokens()));
        }
        return chatClientResponse;
    }

    @Override
    public String getName() {
        return "MyTokenTrackingAdvisor";
    }

    @Override
    public int getOrder() {
        return 1;
    }
}
