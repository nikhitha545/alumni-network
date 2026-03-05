package com.alumni.network.controller;

import com.alumni.network.config.PasswordUtil;
import com.alumni.network.dto.LoginRequest;
import com.alumni.network.model.Alumni;
import com.alumni.network.repository.AlumniRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.*;

@RestController
@RequestMapping("/alumni")
public class AlumniController {
    @Autowired
    private AlumniRepository alumniRepository;
    
    @GetMapping("/")
    public List<Alumni> getAllAlumni() {
        return alumniRepository.findAll();
    }
    
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Alumni alumni) {
        try {
            if (alumni.getPasswordHash() == null || alumni.getPasswordHash().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("detail", "Password is required"));
            }
            if (alumni.getEmail() != null) {
            Optional<Alumni> existing = alumniRepository.findByEmail(alumni.getEmail());
                if (existing.isPresent()) {
                    return ResponseEntity.badRequest().body(Map.of("detail", "Email already registered"));
                }
            }
            
            // Set default values
            alumni.setAlumniId("ALU" + System.currentTimeMillis() + (int)(Math.random() * 1000));
            alumni.setPasswordHash(PasswordUtil.hashPassword(alumni.getPasswordHash()));
            if (alumni.getMentorshipAvailable() == null) {
                alumni.setMentorshipAvailable(true);
            }
            
            Alumni saved = alumniRepository.save(alumni);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("detail", "Registration failed: " + e.getMessage()));
        }
    }
    
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        Alumni alumni = alumniRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));
        
        if (!PasswordUtil.verifyPassword(request.getPassword(), alumni.getPasswordHash())) {
            return ResponseEntity.status(401).body(Map.of("detail", "Invalid email or password"));
        }
        return ResponseEntity.ok(alumni);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Alumni> getProfile(@PathVariable String id) {
        return ResponseEntity.ok(alumniRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Alumni not found")));
    }
    
    @PatchMapping("/{id}/profile")
    public ResponseEntity<Alumni> updateProfile(@PathVariable String id, @RequestBody Map<String, Object> updates) {
        Alumni alumni = alumniRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Alumni not found"));
        
        updates.forEach((key, value) -> {
            switch (key) {
                case "name" -> alumni.setName((String) value);
                case "profilePic" -> alumni.setProfilePic((String) value);
                case "currentRole" -> alumni.setCurrentRole((String) value);
                case "company" -> alumni.setCompany((String) value);
                case "experienceYears" -> alumni.setExperienceYears((Integer) value);
                case "skills" -> alumni.setSkills((String) value);
                case "domain" -> alumni.setDomain((String) value);
                case "location" -> alumni.setLocation((String) value);
            }
        });
        
        return ResponseEntity.ok(alumniRepository.save(alumni));
    }
}
