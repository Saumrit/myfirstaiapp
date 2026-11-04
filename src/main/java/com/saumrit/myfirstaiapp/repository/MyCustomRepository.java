package com.saumrit.myfirstaiapp.repository;

import com.saumrit.myfirstaiapp.model.education.Student;
import jakarta.persistence.Tuple;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MyCustomRepository {
    List<Student> fetchStudentByName(String name);
    int updateAge(String name, Integer currentAge, Integer requiredAge);
    int deleteByRollIdAndCity(String rollId, String city);

    List<Long> getByRollIdAndCity(String rollId, String city);

    List<Tuple> fetchPediatricStudentsByCityInDescOrderByAge(String city);
}
