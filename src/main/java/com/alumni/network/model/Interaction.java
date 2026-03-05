package com.alumni.network.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import lombok.Data;

@Document(collection = "interactions")
@Data
public class Interaction {
    @Id
    private String id;
    
    private String studentId;
    private String alumniId;
    private Double rating;
    private String comment;
    private Double reward;
}
