package com.alumni.network.controller;

import com.alumni.network.config.PasswordUtil;
import com.alumni.network.dto.LoginRequest;
import com.alumni.network.model.*;
import com.alumni.network.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin")
public class AdminController {
    @Autowired
    private AdminRepository adminRepository;
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private AlumniRepository alumniRepository;
    
    @Autowired
    private ConnectionRequestRepository connectionRequestRepository;
    
    @Autowired
    private MessageRepository messageRepository;
    
    @Autowired
    private InteractionRepository interactionRepository;
    
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        Admin admin = adminRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));
        
        if (!PasswordUtil.verifyPassword(request.getPassword(), admin.getPasswordHash())) {
            return ResponseEntity.status(401).body(Map.of("detail", "Invalid credentials"));
        }
        
        return ResponseEntity.ok(Map.of(
                "id", admin.getId(),
                "name", admin.getName(),
                "email", admin.getEmail(),
                "role", admin.getRole(),
                "department", admin.getDepartment() != null ? admin.getDepartment() : ""
        ));
    }
    
    @GetMapping("/stats")
    public Map<String, Object> getStats() {
        long totalStudents = studentRepository.count();
        long totalAlumni = alumniRepository.count();
        long totalConnections = connectionRequestRepository.findAll().stream()
                .filter(c -> "Accepted".equals(c.getStatus())).count();
        long pendingRequests = connectionRequestRepository.findAll().stream()
                .filter(c -> "Pending".equals(c.getStatus())).count();
        long totalMessages = messageRepository.count();
        long totalFeedback = interactionRepository.findAll().stream()
                .filter(i -> i.getRating() != null).count();
        
        LocalDateTime weekAgo = LocalDateTime.now().minusDays(7);
        long recentConnections = connectionRequestRepository.findAll().stream()
                .filter(c -> c.getCreatedAt().isAfter(weekAgo)).count();
        
        return Map.of(
                "total_students", totalStudents,
                "total_alumni", totalAlumni,
                "total_connections", totalConnections,
                "pending_requests", pendingRequests,
                "total_messages", totalMessages,
                "total_feedback", totalFeedback,
                "recent_connections", recentConnections
        );
    }
    
    @GetMapping("/students")
    public List<Map<String, Object>> getAllStudents() {
        return studentRepository.findAll().stream()
                .map(s -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", s.getId());
                    map.put("name", s.getName());
                    map.put("email", s.getEmail());
                    map.put("department", s.getDepartment() != null ? s.getDepartment() : "");
                    map.put("year", s.getYear() != null ? s.getYear() : 0);
                    map.put("skills", s.getSkills() != null ? s.getSkills() : "");
                    map.put("career_goal", s.getCareerGoal() != null ? s.getCareerGoal() : "");
                    return map;
                })
                .collect(Collectors.toList());
    }
    
    @GetMapping("/alumni")
    public List<Map<String, Object>> getAllAlumni() {
        return alumniRepository.findAll().stream()
                .map(a -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", a.getId());
                    map.put("alumni_id", a.getAlumniId());
                    map.put("name", a.getName());
                    map.put("email", a.getEmail() != null ? a.getEmail() : "");
                    map.put("department", a.getDepartment() != null ? a.getDepartment() : "");
                    map.put("graduation_year", a.getGraduationYear() != null ? a.getGraduationYear() : 0);
                    map.put("current_role", a.getCurrentRole() != null ? a.getCurrentRole() : "");
                    map.put("company", a.getCompany() != null ? a.getCompany() : "");
                    map.put("mentorship_available", a.getMentorshipAvailable());
                    return map;
                })
                .collect(Collectors.toList());
    }
    
    @GetMapping("/connections")
    public List<Map<String, Object>> getAllConnections() {
        return connectionRequestRepository.findAll().stream()
                .map(c -> {
                    String studentName = studentRepository.findById(c.getStudentId())
                            .map(Student::getName).orElse("Unknown");
                    String alumniName = alumniRepository.findById(c.getAlumniId())
                            .map(Alumni::getName).orElse("Unknown");
                    
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", c.getId());
                    map.put("student_name", studentName);
                    map.put("alumni_name", alumniName);
                    map.put("status", c.getStatus());
                    map.put("created_at", c.getCreatedAt().toString());
                    return map;
                })
                .collect(Collectors.toList());
    }
    
    @DeleteMapping("/students/{studentId}")
    public ResponseEntity<?> deleteStudent(@PathVariable String studentId) {
        if (!studentRepository.existsById(studentId)) {
            return ResponseEntity.status(404).body(Map.of("detail", "Student not found"));
        }
        studentRepository.deleteById(studentId);
        return ResponseEntity.ok(Map.of("message", "Student deleted successfully"));
    }
    
    @DeleteMapping("/alumni/{alumniId}")
    public ResponseEntity<?> deleteAlumni(@PathVariable String alumniId) {
        if (!alumniRepository.existsById(alumniId)) {
            return ResponseEntity.status(404).body(Map.of("detail", "Alumni not found"));
        }
        alumniRepository.deleteById(alumniId);
        return ResponseEntity.ok(Map.of("message", "Alumni deleted successfully"));
    }
}
