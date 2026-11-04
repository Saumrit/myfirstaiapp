package com.saumrit.myfirstaiapp.controller;

import com.saumrit.myfirstaiapp.tools.MyHelpDeskTools;
import com.saumrit.myfirstaiapp.tools.MyStudentTools;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.cache.semantic.SemanticCacheAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

import java.util.Map;

@RestController
@RequestMapping("/tools")
public class MyToolCallingController {

    private static Logger LOGGER= LoggerFactory.getLogger(MyToolCallingController.class);

    private final ChatClient chatClient;
    private final VectorStore vectorStore;
    public final MyStudentTools myStudentTools;
    public final MyHelpDeskTools myHelpDeskTools;
    private final RestClient qdrantClient;
    private final SemanticCacheAdvisor semanticCacheAdvisor;


    public MyToolCallingController(@Qualifier("chatClientWithMemory")ChatClient chatClient,
                                   VectorStore vectorStore, MyStudentTools myStudentTools, MyHelpDeskTools myHelpDeskTools, RestClient qdrantClient, SemanticCacheAdvisor semanticCacheAdvisor) {
        this.chatClient = chatClient;
        this.vectorStore = vectorStore;
        this.myStudentTools = myStudentTools;
        this.myHelpDeskTools = myHelpDeskTools;
        this.qdrantClient = qdrantClient;
        this.semanticCacheAdvisor = semanticCacheAdvisor;
    }

    @PostMapping("/student-search")
    public String searchDbForStudent(@RequestParam String name,@RequestParam String rollId, @RequestParam String message) {


        return  chatClient
                .prompt("""
                Act as College admin Anwesha, Greet the StudentNicely.
                Answer the student detail by fetching the data from the DB.
                If no result comes, raise a ServiceNow ticket on behalf of him. Use his name  or roll Id or Both for this .
                Ticket must be persist in the Ticket collection and send him the ID.
                Tell him to contact Mob: +91 123789654 and handover them the ticket. Say Bye at the end wish best of luck
                """)
                .tools(myStudentTools,myHelpDeskTools)
                .advisors(semanticCacheAdvisor)
                .advisors(memoryAdvisorSpec ->
                        memoryAdvisorSpec.param(ChatMemory.CONVERSATION_ID, name))
//                .user(message)
//                .user(promptUserSpec -> promptUserSpec.param("name", name)
//                        .param("rollId",rollId))
                .user(user -> user.text("""
        Student name: {name}
        Roll ID: {rollId}
        Student's message: {message}
        """)
                        .param("name", name)
                        .param("rollId", rollId)
                        .param("message", message))
                .call().content();
    }
}
