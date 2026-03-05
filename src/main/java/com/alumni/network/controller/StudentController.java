package com.alumni.network.controller;

import com.alumni.network.config.PasswordUtil;
import com.alumni.network.dto.LoginRequest;
import com.alumni.network.model.Student;
import com.alumni.network.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/students")
public class StudentController {
    @Autowired
    private StudentRepository studentRepository;
    
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Student student) {
        if (student.getPasswordHash() == null || student.getPasswordHash().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("detail", "Password is required"));
        }
        if (studentRepository.findByEmail(student.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("detail", "Email already registered"));
        }
        student.setPasswordHash(PasswordUtil.hashPassword(student.getPasswordHash()));
        return ResponseEntity.ok(studentRepository.save(student));
    }
    
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        Student student = studentRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));
        
        if (!PasswordUtil.verifyPassword(request.getPassword(), student.getPasswordHash())) {
            return ResponseEntity.status(401).body(Map.of("detail", "Invalid email or password"));
        }
        
        System.out.println("Student login successful - ID: " + student.getId() + ", Name: " + student.getName());
        return ResponseEntity.ok(student);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Student> getProfile(@PathVariable String id) {
        return ResponseEntity.ok(studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found")));
    }
    
    @PatchMapping("/{id}")
    public ResponseEntity<Student> updateProfile(@PathVariable String id, @RequestBody Map<String, Object> updates) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        
        updates.forEach((key, value) -> {
            switch (key) {
                case "name" -> student.setName((String) value);
                case "profilePic" -> student.setProfilePic((String) value);
                case "department" -> student.setDepartment((String) value);
                case "year" -> student.setYear((Integer) value);
                case "skills" -> student.setSkills((String) value);
                case "interests" -> student.setInterests((String) value);
                case "careerGoal" -> student.setCareerGoal((String) value);
            }
        });
        
        return ResponseEntity.ok(studentRepository.save(student));
    }
}
