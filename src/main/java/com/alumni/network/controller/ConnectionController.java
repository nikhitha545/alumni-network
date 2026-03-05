package com.alumni.network.controller;

import com.alumni.network.model.ConnectionRequest;
import com.alumni.network.repository.ConnectionRequestRepository;
import com.alumni.network.repository.StudentRepository;
import com.alumni.network.repository.AlumniRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/connect")
public class ConnectionController {
    @Autowired
    private ConnectionRequestRepository connectionRequestRepository;
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private AlumniRepository alumniRepository;
    
    @PostMapping("/request")
    public ResponseEntity<?> sendRequest(@RequestBody Map<String, Object> request) {
        String studentId = String.valueOf(request.get("student_id"));
        String alumniId = String.valueOf(request.get("alumni_id"));
        
        System.out.println("Connection request - studentId: " + studentId + ", alumniId: " + alumniId);
        
        // Handle null values
        if ("null".equals(studentId) || studentId == null || studentId.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("detail", "Student ID is required"));
        }
        if ("null".equals(alumniId) || alumniId == null || alumniId.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("detail", "Alumni ID is required"));
        }
        
        if (!studentRepository.existsById(studentId)) {
            System.out.println("Student not found with ID: " + studentId);
            return ResponseEntity.status(404).body(Map.of("detail", "Student not found"));
        }
        if (!alumniRepository.existsById(alumniId)) {
            System.out.println("Alumni not found with ID: " + alumniId);
            return ResponseEntity.status(404).body(Map.of("detail", "Alumni not found"));
        }
        
        if (connectionRequestRepository.findByStudentIdAndAlumniIdAndStatus(studentId, alumniId, "Pending").isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("detail", "Pending request already exists"));
        }
        
        ConnectionRequest conn = new ConnectionRequest();
        conn.setStudentId(studentId);
        conn.setAlumniId(alumniId);
        conn.setStatus("Pending");
        
        return ResponseEntity.ok(connectionRequestRepository.save(conn));
    }
    
    @GetMapping("/student/{studentId}")
    public List<ConnectionRequest> getStudentRequests(@PathVariable String studentId) {
        return connectionRequestRepository.findByStudentId(studentId);
    }
    
    @GetMapping("/alumni/{alumniId}")
    public List<ConnectionRequest> getAlumniRequests(@PathVariable String alumniId) {
        return connectionRequestRepository.findByAlumniId(alumniId);
    }
    
    @PostMapping("/{requestId}/status")
    public ResponseEntity<ConnectionRequest> updateStatus(
            @PathVariable String requestId,
            @RequestBody Map<String, String> body) {
        
        ConnectionRequest conn = connectionRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Connection request not found"));
        
        String status = body.get("status");
        if (!List.of("Pending", "Accepted", "Rejected").contains(status)) {
            return ResponseEntity.badRequest().build();
        }
        
        conn.setStatus(status);
        return ResponseEntity.ok(connectionRequestRepository.save(conn));
    }
}
