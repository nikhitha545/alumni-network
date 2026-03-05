package com.alumni.network.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import java.time.LocalDateTime;

@Document(collection = "connection_requests")
@Data
public class ConnectionRequest {
    @Id
    private String id;
    
    @Field("student_id")
    @JsonProperty("student_id")
    private String studentId;
    
    @Field("alumni_id")
    @JsonProperty("alumni_id")
    private String alumniId;
    
    private String status = "Pending";
    
    @Field("created_at")
    @JsonProperty("created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
}
