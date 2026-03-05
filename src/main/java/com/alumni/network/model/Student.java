package com.alumni.network.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;
import lombok.Data;

@Document(collection = "students")
@Data
public class Student {
    @Id
    private String id;
    
    private String name;
    
    @Indexed(unique = true)
    private String email;
    
    private String passwordHash;
    private String profilePic;
    private String department;
    private Integer year;
    private String skills;
    private String interests;
    private String careerGoal;
}
