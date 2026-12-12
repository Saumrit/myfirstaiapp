package com.saumrit.myfirstaiapp.controller;

import com.saumrit.myfirstaiapp.model.education.Student;
import com.saumrit.myfirstaiapp.tools.MyHelpDeskTools;
import com.saumrit.myfirstaiapp.tools.MyStudentTools;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.cache.semantic.SemanticCacheAdvisor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.StructuredOutputValidationAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.ai.converter.ListOutputConverter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.convert.support.DefaultConversionService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

import static org.apache.poi.hslf.record.RecordTypes.List;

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

    @PostMapping("/student-search/admin")
    public String searchDbForStudent(@RequestParam String name,@RequestParam String rollId, @RequestParam String message) {


        return  chatClient
                .prompt("""
                Act as College admin Anwesha, Greet the Admin User Nicely.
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

    @PostMapping("/student-search/student")
    public String searchDbForStudentByStudent(@RequestParam String name,@RequestParam String rollId, @RequestParam String message) {


        return  chatClient
                .prompt("""
                Act as College admin Anwesha, Greet the Student Nicely.
                Answer the student detail by fetching the data from the DB using the provided name and rollId Both.
                Reply only if exactly one record is returned, otherwise raise ticket. Because this is not expected behaviour.
                While raising ServiceNow ticket on behalf of him. Use his name  and roll Id and also the reason why this ticket is raised.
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
    @PostMapping("/student-search/structured-output/structuredOutputValidationAdvisor")
    public List<Student> searchStudentWithStructuredOutputValidationAdvisor(@RequestParam String name,@RequestParam String rollId, @RequestParam String message) {

        StructuredOutputValidationAdvisor structuredOutputValidationAdvisor= StructuredOutputValidationAdvisor.builder()
                .outputType(new ParameterizedTypeReference<List<Student>>() {
                })
                .maxRepeatAttempts(4)
                .build();

        return  chatClient
                .prompt("""
                Act as College admin Anwesha, Greet the Student Nicely.
                Answer the student detail by fetching the data from the DB using the provided name and rollId Both.
                Reply only if exactly one record is returned, otherwise raise ticket. Because this is not expected behaviour.
                While raising ServiceNow ticket on behalf of him. Use his name  and roll Id and also the reason why this ticket is raised.
                Ticket must be persist in the Ticket collection and send him the ID.
                Tell him to contact Mob: +91 123789654 and handover them the ticket. Say Bye at the end wish best of luck
                """)
                .tools(myStudentTools,myHelpDeskTools)
                .advisors(structuredOutputValidationAdvisor)
                .user(user -> user.text("""
        Student name: {name}
        Roll ID: {rollId}
        Student's message: {message}
        """)
                        .param("name", name)
                        .param("rollId", rollId)
                        .param("message", message))
                .call().entity(new ParameterizedTypeReference<List<Student>>() {
                }, ChatClient.EntityParamSpec::validateSchema);
    }

    @PostMapping("/student-search/structured-output/structuredOutputConvertor")
    public List<Student> searchStudentWithStructuredOutputConvertor(@RequestParam String name,@RequestParam String rollId, @RequestParam String message) {

        var converter = new BeanOutputConverter<>(
                new ParameterizedTypeReference<List<Student>>() {});

        return  chatClient
                .prompt("""
                Act as College admin Anwesha, Greet the Student Nicely.
                Answer the student detail by fetching the data from the DB using the provided name and rollId Both.
                Reply only if exactly one record is returned, otherwise raise ticket. Because this is not expected behaviour.
                While raising ServiceNow ticket on behalf of him. Use his name  and roll Id and also the reason why this ticket is raised.
                Ticket must be persist in the Ticket collection and send him the ID.
                Tell him to contact Mob: +91 123789654 and handover them the ticket. Say Bye at the end wish best of luck
                """)
                .tools(myStudentTools,myHelpDeskTools)
                .user(user -> user.text("""
        Student name: {name}
        Roll ID: {rollId}
        Student's message: {message}
        """)
                        .param("name", name)
                        .param("rollId", rollId)
                        .param("message", message))
                .call().entity(converter);

    }
}
