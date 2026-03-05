package com.alumni.network.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;
import lombok.Data;

@Document(collection = "alumni")
@Data
public class Alumni {
    @Id
    private String id;
    
    @Indexed(unique = true)
    private String alumniId;
    
    private String name;
    
    @Indexed(unique = true)
    private String email;
    
    private String passwordHash;
    private String profilePic;
    private Integer graduationYear;
    private String department;
    private String currentRole;
    private String company;
    private Integer experienceYears;
    private String skills;
    private String domain;
    private String location;
    private Boolean mentorshipAvailable = true;
}
