package com.saumrit.myfirstaiapp.repository;

import com.saumrit.myfirstaiapp.model.education.Address;
import com.saumrit.myfirstaiapp.model.education.Student;
import com.saumrit.myfirstaiapp.model.education.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.*;
import com.saumrit.myfirstaiapp.model.*;

import java.util.List;

public class MyCustomRepositoryImpl implements  MyCustomRepository {

    @PersistenceContext
    EntityManager entityManager;


    @Override
    public List<Student> fetchStudentByName(String name) {
        CriteriaBuilder criteriaBuilder= entityManager.getCriteriaBuilder();
        CriteriaQuery<Student> studentCriteriaQuery= criteriaBuilder.createQuery(Student.class);
        Root<Student> studentRoot= studentCriteriaQuery.from(Student.class);
        //Metamodel m= entityManager.getMetamodel();
        //EntityType<Student> s= m.entity(Student.class);
        //Below is not typesafe as we are using the String based fetching --> StudentRoot.get("name")
        //Hence metamodel is used
        //studentCriteriaQuery.select(studentRoot).where(criteriaBuilder.equal(studentRoot.get("name"),name));
        studentCriteriaQuery.select(studentRoot).where(criteriaBuilder.equal(studentRoot.get(Student_.NAME),name));
        return entityManager.createQuery(studentCriteriaQuery).getResultList();
    }

    /**
     * @param name
     * @param currentAge
     * @param requiredAge
     * @return
     */
    @Override
    public int updateAge(String name, Integer currentAge, Integer requiredAge) {
        CriteriaBuilder criteriaBuilder= entityManager.getCriteriaBuilder();
        CriteriaUpdate<Student> studentCriteriaUpdate=criteriaBuilder.createCriteriaUpdate(Student.class);
        Root<Student> root= studentCriteriaUpdate.from(Student.class);


        studentCriteriaUpdate.where(criteriaBuilder.and(
                criteriaBuilder.equal(root.get(Student_.NAME),name),
                criteriaBuilder.equal(root.get(Student_.AGE),currentAge)))
                .set(root.get(Student_.AGE),requiredAge)
                ;
        return entityManager.createQuery(studentCriteriaUpdate).executeUpdate();
    }

    @Override
    public int deleteByRollIdAndCity(String rollId,String city) {
        CriteriaBuilder criteriaBuilder= entityManager.getCriteriaBuilder();
        CriteriaDelete<Student> studentCriteriaDelete = criteriaBuilder.createCriteriaDelete(Student.class);
        Root<Student> studentRoot= studentCriteriaDelete.from(Student.class);

        CriteriaQuery<Long> studentCriteriaQuery= criteriaBuilder.createQuery(Long.class);
        Root<Student> studentRoot1= studentCriteriaQuery.from(Student.class) ;
        Subquery<Long> studentSubquery= studentCriteriaQuery.subquery(Long.class);
        Root<Student> subQueryRoot= studentSubquery.from(Student.class);
        Join<Student, Address> theJoin= subQueryRoot.join(Student_.address);
        studentSubquery.select(subQueryRoot.get(Student_.ID))
                        .
                where(criteriaBuilder.and(
                criteriaBuilder.equal(subQueryRoot.get(Student_.ROLL_ID),rollId),
                criteriaBuilder.equal(theJoin.get(Address_.CITY),city)));

        studentCriteriaQuery.select(studentRoot1.get(Student_.ID)).where(studentRoot1.get(Student_.ID).in(studentSubquery));
        List<Long> theIds= entityManager.createQuery(studentCriteriaQuery).getResultList();
        if(theIds.isEmpty())
            return 0;

        studentCriteriaDelete.where(studentRoot.get(Student_.ID).in(theIds));
        return entityManager.createQuery(studentCriteriaDelete).executeUpdate();

    }

    @Override
    public List<Long> getByRollIdAndCity(String rollId,String city) {
        CriteriaBuilder criteriaBuilder= entityManager.getCriteriaBuilder();
        CriteriaQuery<Student> studentCriteriaSelect = criteriaBuilder.createQuery(Student.class);
        Root<Student> studentRoot= studentCriteriaSelect.from(Student.class);

        Subquery<Long> studentSubquery= studentCriteriaSelect.subquery(Long.class);
        Root<Student> subQueryRoot= studentSubquery.from(Student.class);
        Join<Student, Address> theJoin= subQueryRoot.join(Student_.ADDRESS);
        studentSubquery.select(studentRoot.get(Student_.ID)).
                where(criteriaBuilder.and(
                        criteriaBuilder.equal(studentRoot.get(Student_.ROLL_ID),rollId),
                        criteriaBuilder.equal(theJoin.get(Address_.CITY),city)));

        studentCriteriaSelect.where(studentRoot.get(Student_.ID).in(studentSubquery));
        return entityManager.createQuery(studentCriteriaSelect).getResultStream().map(Student::getId).toList();
    }

    @Override
    public List<Tuple> fetchPediatricStudentsByCityInDescOrderByAge(String city) {
        CriteriaBuilder criteriaBuilder= entityManager.getCriteriaBuilder();

        CriteriaQuery<Tuple> tupleCriteriaQuery= criteriaBuilder.createTupleQuery();
        Root<Student> studentRoot= tupleCriteriaQuery.from(Student.class);
        Join<Student,Address> addressJoin= studentRoot.join(Student_.address);

        tupleCriteriaQuery.multiselect(
                studentRoot.get(Student_.AGE)
                ,studentRoot.get(Student_.bioData).get(BioData_.FATHERS_NAME).alias("father")
                ,studentRoot.get(Student_.bioData).get(BioData_.MOTHERS_NAME).alias("mother")
                ,studentRoot.get(Student_.name)
                ,addressJoin.get(Address_.city)
        );

        Predicate agePredicate= criteriaBuilder.le(studentRoot.get(Student_.age),18);
        Predicate addressPredicate= criteriaBuilder.equal(addressJoin.get(Address_.city),city);
        tupleCriteriaQuery.where(criteriaBuilder.and(agePredicate,addressPredicate));

        tupleCriteriaQuery.orderBy(criteriaBuilder.desc(studentRoot.get(Student_.age)));

        List<Tuple> resultList= entityManager.createQuery(tupleCriteriaQuery).getResultList();
        return resultList;

    }


}
