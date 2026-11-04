package com.saumrit.myfirstaiapp.model.education;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;

import java.util.List;
import java.util.Objects;



@Entity(name = "Student")//if i give any other name , that i have to use instead of Student, under @Query
@Access(AccessType.FIELD)
//@NamedQueries({
//        @NamedQuery(name="Student.findNRIStudentsFromGivenState",
//                query = "select s from Student s where s.bioData.nriStatus= true") // s.address.state= ?1 AND
//})
@Cacheable(value = true)
@NamedEntityGraph(attributeNodes = {@NamedAttributeNode("address"), @NamedAttributeNode("bioData")})
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private long id;

    private String rollId;
    private String name;
    private String standard;
    private Integer age;
    @OneToOne(orphanRemoval = true,cascade = {CascadeType.ALL},fetch = FetchType.LAZY)
    @JoinColumn(name = "address_id",referencedColumnName = "id")
    @JsonManagedReference
    private Address address;

//    @OneToOne
//    @JoinColumns({
//            @JoinColumn(name = "assignments_student_id",referencedColumnName = "studentId"),
//            @JoinColumn(name = "assignments_subject_id",referencedColumnName ="subjectId" )
//    })
//    private Assignment assignment;

    @Embedded
    @Basic(fetch = FetchType.LAZY)
    private BioData bioData;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "awardsList")
    private List<String> awardsOwned;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "ONLINE_COURSE_ENROLLMENT",
    joinColumns = @JoinColumn(name = "student_ID", referencedColumnName = "id"),
    inverseJoinColumns = @JoinColumn(name = "course_Name", referencedColumnName = "courseName"))
    private List<TutorialCourse> tutorialCourses;
    //As i can see here , for courses, i used the name instead of ID
    //Since name and Id Both are Unique in my case
    //No Course pf same category will have same name
    //for eg. Two SpringBoot courses are there :
    //1> SpringBoot By Mr. Saumrit
    //2> Chappar-Faad SpringBoot By Ms. DunDunLisa


    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getRollId() {
        return rollId;
    }

    public void setRollId(String rollId) {
        this.rollId = rollId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getStandard() {
        return standard;
    }

    public void setStandard(String standard) {
        this.standard = standard;
    }

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public BioData getBioData() {
        return bioData;
    }

    public void setBioData(BioData bioData) {
        this.bioData = bioData;
    }

    public List<String> getAwardsOwned() {
        return awardsOwned;
    }

    public void setAwardsOwned(List<String> awardsOwned) {
        this.awardsOwned = awardsOwned;
    }

    public List<TutorialCourse> getTutorialCourses() {
        return tutorialCourses;
    }

    public void setTutorialCourses(List<TutorialCourse> tutorialCourses) {
        this.tutorialCourses = tutorialCourses;
    }

    public Student() {
    }

    public Student(long id, List<TutorialCourse> tutorialCourses, List<String> awardsOwned, BioData bioData, Address address, Integer age, String standard, String name, String rollId) {
        this.id = id;
        this.tutorialCourses = tutorialCourses;
        this.awardsOwned = awardsOwned;
        this.bioData = bioData;
        this.address = address;
        this.age = age;
        this.standard = standard;
        this.name = name;
        this.rollId = rollId;
    }



    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Student student)) return false;
        return id == student.id && Objects.equals(rollId, student.rollId) && Objects.equals(name, student.name) && Objects.equals(standard, student.standard) && Objects.equals(age, student.age);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, rollId, name, standard, age);
    }
}
