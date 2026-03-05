package com.alumni.network.controller;

import com.alumni.network.model.Message;
import com.alumni.network.repository.MessageRepository;
import com.alumni.network.repository.StudentRepository;
import com.alumni.network.repository.AlumniRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import jakarta.servlet.http.HttpServletRequest;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

@RestController
@RequestMapping("/chat")
public class ChatController {
    @Autowired
    private MessageRepository messageRepository;
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private AlumniRepository alumniRepository;
    
    private static final String UPLOAD_DIR = "uploads/";
    private static final List<String> ALLOWED_TYPES = Arrays.asList("image/jpeg", "image/jpg", "image/png", "application/pdf");
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024;
    
    @PostMapping("/send")
    public ResponseEntity<?> sendMessage(HttpServletRequest request) {
        try {
            String senderId = request.getParameter("sender_id");
            String receiverId = request.getParameter("receiver_id");
            String senderType = request.getParameter("sender_type");
            String message = request.getParameter("message");
            
            System.out.println("Received parameters: senderId=" + senderId + ", receiverId=" + receiverId + ", senderType=" + senderType);
            System.out.println("Message: " + message);
            
            MultipartFile file = null;
            if (request instanceof MultipartHttpServletRequest) {
                MultipartHttpServletRequest multipartRequest = (MultipartHttpServletRequest) request;
                file = multipartRequest.getFile("file");
                System.out.println("File: " + (file != null ? file.getOriginalFilename() : "null"));
            }
        
            if (senderId == null || receiverId == null || senderType == null) {
                return ResponseEntity.badRequest().body(Map.of("detail", "Missing required parameters"));
            }
            
            if (!senderType.equals("student") && !senderType.equals("alumni")) {
                return ResponseEntity.badRequest().body(Map.of("detail", "Invalid sender type"));
            }
            
            String receiverType = senderType.equals("student") ? "alumni" : "student";
            
            if (message == null && (file == null || file.isEmpty())) {
                return ResponseEntity.badRequest().body(Map.of("detail", "Message or file required"));
            }
            
            Message msg = new Message();
            msg.setSenderId(senderId);
            msg.setReceiverId(receiverId);
            msg.setSenderType(senderType);
            msg.setReceiverType(receiverType);
            msg.setContent(message != null ? message : "[File]");
            
            if (file != null && !file.isEmpty()) {
                try {
                    if (!ALLOWED_TYPES.contains(file.getContentType())) {
                        return ResponseEntity.badRequest().body(Map.of("detail", "Only JPG, PNG and PDF allowed"));
                    }
                    if (file.getSize() > MAX_FILE_SIZE) {
                        return ResponseEntity.badRequest().body(Map.of("detail", "File too large (Max 5MB)"));
                    }
                    
                    String uniqueFilename = UUID.randomUUID() + "_" + file.getOriginalFilename();
                    Path uploadPath = Paths.get(UPLOAD_DIR);
                    if (!Files.exists(uploadPath)) {
                        Files.createDirectories(uploadPath);
                    }
                    
                    Path filePath = uploadPath.resolve(uniqueFilename);
                    Files.write(filePath, file.getBytes());
                    
                    msg.setFileUrl("/uploads/" + uniqueFilename);
                    msg.setFileType(file.getContentType());
                    msg.setFileName(file.getOriginalFilename());
                } catch (Exception e) {
                    return ResponseEntity.status(500).body(Map.of("detail", "File upload failed"));
                }
            }
        
            return ResponseEntity.ok(messageRepository.save(msg));
        } catch (Exception e) {
            System.err.println("Error in sendMessage: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("detail", "Internal server error: " + e.getMessage()));
        }
    }
    
    @GetMapping("/history/{studentId}/{alumniId}")
    public List<Message> getChatHistory(@PathVariable String studentId, @PathVariable String alumniId) {
        return messageRepository.findChatHistory(studentId, "student", alumniId, "alumni");
    }
    
    @GetMapping("/real/history")
    public List<Message> getRealChatHistory(
            @RequestParam String user1Id,
            @RequestParam String user1Type,
            @RequestParam String user2Id,
            @RequestParam String user2Type) {
        return messageRepository.findChatHistory(user1Id, user1Type, user2Id, user2Type);
    }
    
    @GetMapping("/unread/{userId}")
    public ResponseEntity<?> getUnreadCount(@PathVariable String userId, @RequestParam String userType, @RequestParam(required = false) String fromUserId) {
        try {
            long unreadCount;
            if (fromUserId != null) {
                // Count unread messages from specific user
                unreadCount = messageRepository.findAll().stream()
                    .filter(m -> m.getReceiverId().equals(userId) && 
                               m.getReceiverType().equals(userType) &&
                               m.getSenderId().equals(fromUserId) &&
                               !Boolean.TRUE.equals(m.getIsRead()))
                    .count();
            } else {
                // Count all unread messages
                unreadCount = messageRepository.findAll().stream()
                    .filter(m -> m.getReceiverId().equals(userId) && 
                               m.getReceiverType().equals(userType) && 
                               !Boolean.TRUE.equals(m.getIsRead()))
                    .count();
            }
            
            return ResponseEntity.ok(Map.of("unread_count", unreadCount));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("detail", "Error getting unread count"));
        }
    }
    
    @PostMapping("/mark-read/{senderId}/{receiverId}")
    public ResponseEntity<?> markAsRead(@PathVariable String senderId, @PathVariable String receiverId, @RequestParam String userType) {
        try {
            List<Message> messages = messageRepository.findAll();
            List<Message> toUpdate = messages.stream()
                .filter(m -> m.getSenderId().equals(senderId) && 
                           m.getReceiverId().equals(receiverId) && 
                           m.getReceiverType().equals(userType) &&
                           !Boolean.TRUE.equals(m.getIsRead()))
                .toList();
            
            toUpdate.forEach(m -> {
                m.setIsRead(true);
                messageRepository.save(m);
            });
            
            return ResponseEntity.ok(Map.of("message", "Messages marked as read", "updated", toUpdate.size()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("detail", "Error marking messages as read"));
        }
    }
    
    @GetMapping("/user/details")
    public ResponseEntity<?> getUserDetails(@RequestParam String userId, @RequestParam String userType) {
        if (userType.equals("student")) {
            return studentRepository.findById(userId)
                    .map(s -> ResponseEntity.ok(Map.of(
                            "id", s.getId(),
                            "name", s.getName(),
                            "email", s.getEmail(),
                            "profile_pic", s.getProfilePic() != null ? s.getProfilePic() : ""
                    )))
                    .orElse(ResponseEntity.notFound().build());
        } else {
            return alumniRepository.findById(userId)
                    .map(a -> ResponseEntity.ok(Map.of(
                            "id", a.getId(),
                            "name", a.getName(),
                            "email", a.getEmail(),
                            "profile_pic", a.getProfilePic() != null ? a.getProfilePic() : ""
                    )))
                    .orElse(ResponseEntity.notFound().build());
        }
    }
}
