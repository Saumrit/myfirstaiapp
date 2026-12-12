package com.saumrit.myfirstaiapp.tools;

import com.saumrit.myfirstaiapp.model.education.Student;
import com.saumrit.myfirstaiapp.repository.MyStudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class MyStudentTools {

    public static final Logger LOGGER = LoggerFactory.getLogger(MyStudentTools.class);

    private final MyStudentRepository myStudentRepository;

    public MyStudentTools(MyStudentRepository myStudentRepository) {
        this.myStudentRepository = myStudentRepository;
    }

    @Tool(name = "getStudentDetailByNameOrRoll"
    ,description = "Get the student details from the database using the name or rollId, either of these one. This is for Admin users only ")
    public List<Student>  getStudentTool(@ToolParam(description = "Value represent the Student's name", required = false) String name,
                                         @ToolParam(description = "Value represent the Student's RollId", required = false)String  rollId){
        LOGGER.info("Fetching Student detail using name OR RollId, called by ");
        return myStudentRepository.findByNameOrRollId(name,rollId);
    }

    @Tool(name = "getStudentDetailByNameAndRoll"
            ,description = "Get the student details from the database using the name and rollId both. This is used by Student users only")
    public List<Student>  getStudentByNameAndRollTool(@ToolParam(description = "Value represent the Student's name", required = false) String name,
                                         @ToolParam(description = "Value represent the Student's RollId", required = false)String  rollId){
        LOGGER.info("Fetching Student detail using name And RollId, called by Student");
        return myStudentRepository.findByNameAndRollId(name,rollId);

    }


}
