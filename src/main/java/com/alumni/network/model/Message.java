package com.alumni.network.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import lombok.Data;
import java.time.LocalDateTime;

@Document(collection = "messages")
@Data
public class Message {
    @Id
    private String id;
    
    private String senderId;
    private String receiverId;
    private String senderType;
    private String receiverType;
    private String content;
    private String fileUrl;
    private String fileType;
    private String fileName;
    private Boolean isRead = false;
    private LocalDateTime createdAt = LocalDateTime.now();
}
