package com.saumrit.myfirstaiapp.model.education;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;


@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString(exclude = "theStudent")//this is add on  to avoid stackOverflow due to circular dependency issue
@Entity(name = "address")//just fpr bak-chodi , i used this annotation
public class Address {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    public long id;
    public String city;

    @Column()
    public Long houseRegNumber;
    public String state;
    public Integer zipcode;
    public String country;
    @OneToOne(mappedBy = "address")
    @JsonBackReference
    public Student theStudent;
    //here if i do not use this annotation , i will get stackOverFLow exception during toString() as student has address which has student which has address ......
}
