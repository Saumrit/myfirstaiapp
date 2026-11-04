package com.saumrit.myfirstaiapp.model.education;

import com.saumrit.myfirstaiapp.model.enums.CourseCategory;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class TutorialCourse {
    @Id
    @GeneratedValue(strategy=GenerationType.SEQUENCE)
    private Long id;
    private String courseName;
    //No Course of same category will have same name
    //for eg. Two SpringBoot courses are there :
    //1> SpringBoot By Mr. Saumrit, Core Java By Saumrit
    //2> Chappar-Faad SpringBoot By Ms. DunDunLisa, Full-Paisa-Wassol Core Java By Ms DunDunLisa


    //ALTER TABLE tutorial_course MODIFY COLUMN category ENUM('SPRING_BOOT',
    // 'CORE_JAVA', 'FINANCE', 'LAW', 'PHYSICS', 'CHEMISTRY', 'PSYCHOLOGY', 'WALL_ART');
    //If there is any new addition to the course categpry , i hae to manually run this to update in the DB
    //There is a issue , MySQL Table is having initial values of categories as the data type of this category column in the table.
    //SO i need to update there manually and then i can go ahead with my api for newly added categories.
    //ddl.update= true property did not work here in automatic update.
    @Enumerated(EnumType.STRING)
    private CourseCategory category;


    private String tutorialWebsite;
    private String tutorName;
    private Boolean paidStatus;

//    @ManyToMany(mappedBy = "tutorialCourses")
//    private List<Student> student;
}
