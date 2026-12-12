package com.saumrit.myfirstaiapp.tools;

import com.saumrit.myfirstaiapp.model.HelpDeskTicket;
import com.saumrit.myfirstaiapp.model.education.Student;
import com.saumrit.myfirstaiapp.repository.MyHelpDeskTicketRepository;
import com.saumrit.myfirstaiapp.repository.MyStudentRepository;
import org.apache.commons.lang3.ObjectUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class MyHelpDeskTools {

    public static final Logger LOGGER = LoggerFactory.getLogger(MyHelpDeskTools.class);

    private final MyHelpDeskTicketRepository myHelpDeskTicketRepository;

    public MyHelpDeskTools(MyHelpDeskTicketRepository myHelpDeskTicketRepository) {
        this.myHelpDeskTicketRepository = myHelpDeskTicketRepository;
    }


    @Tool(name = "my_helpdesk_tool"
    ,description = "Create a Helpdesk ticket and persist in the DB using students's detail")
    public HelpDeskTicket  getStudentTool(@ToolParam(description = "Value represent the Student's name", required = false) String name,
                                          @ToolParam(description = "Value represent the Student's RollId", required = false)String  rollId,
                                            @ToolParam(description = "Value represent the Ticket description or reason", required = true)String  reason){
        LOGGER.info("Creating the HelpDeskticket for the student with name OR RollId");
        if(ObjectUtils.isEmpty(name) && ObjectUtils.isEmpty(rollId))
            throw new RuntimeException("No ticket could be created as name and roll is bank for the student");
        HelpDeskTicket helpDeskTicket= new HelpDeskTicket();
        helpDeskTicket.setName(name);
        helpDeskTicket.setRollId(rollId);
        helpDeskTicket.setReason(reason);
        return myHelpDeskTicketRepository.save(helpDeskTicket);

    }
}
