package com.alumni.network.controller;

import com.alumni.network.dto.RecommendationDTO;
import com.alumni.network.model.Alumni;
import com.alumni.network.model.Student;
import com.alumni.network.repository.AlumniRepository;
import com.alumni.network.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/recommend")
public class RecommendationController {
    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private AlumniRepository alumniRepository;
    
    @GetMapping("/student/{studentId}")
    public List<RecommendationDTO> getRecommendations(
            @PathVariable String studentId,
            @RequestParam(defaultValue = "10") int topK) {
        
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        
        List<Alumni> alumniList = alumniRepository.findByMentorshipAvailable(true);
        List<RecommendationDTO> recommendations = new ArrayList<>();
        
        for (Alumni alumni : alumniList) {
            double score = computeSkillScore(student.getSkills(), alumni.getSkills());
            String reason = score == 0 ? "No matching skills" : 
                    "Common skills: " + getCommonSkills(student.getSkills(), alumni.getSkills());
            
            recommendations.add(RecommendationDTO.from(alumni, Math.round(score * 100.0) / 100.0, reason));
        }
        
        recommendations.sort((a, b) -> Double.compare(b.getMatchScore(), a.getMatchScore()));
        Collections.shuffle(recommendations.subList(0, Math.min(recommendations.size(), topK)));
        
        return recommendations.stream().limit(topK).collect(Collectors.toList());
    }
    
    private double computeSkillScore(String studentSkills, String alumniSkills) {
        if (studentSkills == null || alumniSkills == null) return 0.0;
        
        Set<String> studentSet = Arrays.stream(studentSkills.split(","))
                .map(String::trim).map(String::toLowerCase).collect(Collectors.toSet());
        Set<String> alumniSet = Arrays.stream(alumniSkills.split(","))
                .map(String::trim).map(String::toLowerCase).collect(Collectors.toSet());
        
        if (studentSet.isEmpty()) return 0.0;
        
        Set<String> common = new HashSet<>(studentSet);
        common.retainAll(alumniSet);
        
        return (double) common.size() / studentSet.size();
    }
    
    private String getCommonSkills(String studentSkills, String alumniSkills) {
        if (studentSkills == null || alumniSkills == null) return "";
        
        Set<String> studentSet = Arrays.stream(studentSkills.split(","))
                .map(String::trim).collect(Collectors.toSet());
        Set<String> alumniSet = Arrays.stream(alumniSkills.split(","))
                .map(String::trim).collect(Collectors.toSet());
        
        studentSet.retainAll(alumniSet);
        return String.join(", ", studentSet);
    }
}
