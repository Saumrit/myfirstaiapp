package com.saumrit.myfirstaiapp.controller;

import com.saumrit.myfirstaiapp.advisors.MyTokenTrackingAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/prompttemplate")
public class PromptTemplateController {

    private final ChatClient chatClient;
    private final Resource leavePolicySupportTemplate;


    public PromptTemplateController(ChatClient.Builder builder
            , @Value("classpath:/templates/HrTemplateForLeavePolicy.st") Resource leavePolicySupportTemplate) {

        this.chatClient = builder.build();
        this.leavePolicySupportTemplate = leavePolicySupportTemplate;
    }

    @GetMapping("/leavePolicy/chat")
    public String helpdeskChatWithPromptTemplate(@RequestParam String name, @RequestParam String message){
        return chatClient
                .prompt()
                .advisors(new MyTokenTrackingAdvisor())
                .user(promptUserSpec ->
                        promptUserSpec.text(leavePolicySupportTemplate)
                                .param("name", name)
                                .param("message",message))
                .options(ChatOptions.builder().topP(0.9))
                .call().content();
    }

    @GetMapping("/leavePolicy/chat/1")
    public String helpdeskChatWithPromptTemplate1(@RequestParam String name, @RequestParam String message){
        return chatClient
                .prompt()
                .system(leavePolicySupportTemplate)
                .user(name)
                .user(message)
                .call().content();
    }
}
