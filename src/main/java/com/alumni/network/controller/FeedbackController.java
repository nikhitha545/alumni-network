package com.alumni.network.controller;

import com.alumni.network.model.Interaction;
import com.alumni.network.repository.InteractionRepository;
import com.alumni.network.repository.StudentRepository;
import com.alumni.network.repository.AlumniRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/feedback")
public class FeedbackController {
    @Autowired
    private InteractionRepository interactionRepository;
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private AlumniRepository alumniRepository;
    
    @PostMapping("/")
    public ResponseEntity<?> submitFeedback(@RequestBody Map<String, Object> request) {
        String studentId = (String) request.get("student_id");
        String alumniId = (String) request.get("alumni_id");
        
        if (!studentRepository.existsById(studentId)) {
            return ResponseEntity.status(404).body(Map.of("detail", "Student not found"));
        }
        if (!alumniRepository.existsById(alumniId)) {
            return ResponseEntity.status(404).body(Map.of("detail", "Alumni not found"));
        }
        
        Interaction interaction = new Interaction();
        interaction.setStudentId(studentId);
        interaction.setAlumniId(alumniId);
        
        if (request.containsKey("rating")) {
            Double rating = ((Number) request.get("rating")).doubleValue();
            interaction.setRating(rating);
            interaction.setReward(rating / 5.0);
        }
        
        if (request.containsKey("comment")) {
            interaction.setComment((String) request.get("comment"));
        }
        
        return ResponseEntity.ok(interactionRepository.save(interaction));
    }
    
    @GetMapping("/")
    public List<Interaction> listFeedback() {
        return interactionRepository.findAll();
    }
}
