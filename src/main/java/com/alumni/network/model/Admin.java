package com.alumni.network.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;
import lombok.Data;
import java.time.LocalDateTime;

@Document(collection = "admins")
@Data
public class Admin {
    @Id
    private String id;
    
    private String name;
    
    @Indexed(unique = true)
    private String email;
    
    private String passwordHash;
    private String role;
    private String department;
    private LocalDateTime createdAt = LocalDateTime.now();
}
