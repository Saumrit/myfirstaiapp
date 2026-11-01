package com.saumrit.myfirstaiapp.controller;

import com.saumrit.myfirstaiapp.model.LeavePolicyDTO;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/chat-memory")
public class ChatMemoryController {

    private final ChatClient chatClient;
    private final Resource leavePolicySupportTemplate;


    public ChatMemoryController(@Qualifier("chatClientWithMemory") ChatClient chatClient
            , @Value("classpath:/templates/HrTemplateForLeavePolicy.st") Resource leavePolicySupportTemplate) {

        this.chatClient = chatClient;
        this.leavePolicySupportTemplate = leavePolicySupportTemplate;
    }

    @GetMapping("/leavePolicy/chat")
    public String helpdeskChatWithPromptTemplate(@RequestParam String name, @RequestParam String message){
        return chatClient
                .prompt()
                .system(leavePolicySupportTemplate)
                .user(promptUserSpec ->
                        promptUserSpec.text(leavePolicySupportTemplate)
                                .param("name", name)
                                .param("message",message))
                .advisors(memoryAdvisorSpec ->
                        memoryAdvisorSpec.param(ChatMemory.CONVERSATION_ID, name))
                .call().content();
    }
}
