package com.saumrit.myfirstaiapp.controller;

import com.saumrit.myfirstaiapp.model.LeavePolicyDTO;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/advisors")
public class PromptTemplateWithAdvisorController {

    private final ChatClient chatClient;
    private final Resource leavePolicySupportTemplate;


    public PromptTemplateWithAdvisorController(@Qualifier("basicChatClientWithDefaultAdvisor") ChatClient chatClient
            , @Value("classpath:/templates/HrTemplateForLeavePolicyNoDynamicPlaceHolder.st") Resource leavePolicySupportTemplate) {

        this.chatClient = chatClient;
        this.leavePolicySupportTemplate = leavePolicySupportTemplate;
    }

    @GetMapping("/leavePolicy/chat")
    public String helpdeskChatWithPromptTemplate(@RequestParam String name, @RequestParam String message){
        return chatClient
                .prompt()
                .system(leavePolicySupportTemplate)
                .user(name)
                .user(message)
                .call().content();
    }

    @GetMapping("/leavePolicy/chat/entity")
    public ResponseEntity<LeavePolicyDTO> helpdeskChatWithPromptTemplate1(@RequestParam String name, @RequestParam String message){
        LeavePolicyDTO leavePolicyDTO= chatClient
                .prompt()
                .system(leavePolicySupportTemplate)
                .user(name)
                .user(message)
                .call()
                .entity(LeavePolicyDTO.class);

        return ResponseEntity.ok(leavePolicyDTO);
    }


}
