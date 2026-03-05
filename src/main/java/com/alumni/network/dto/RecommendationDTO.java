package com.alumni.network.dto;

import com.alumni.network.model.Alumni;
import lombok.Data;

@Data
public class RecommendationDTO {
    private String id;
    private String alumniId;
    private String name;
    private String email;
    private String profilePic;
    private Integer graduationYear;
    private String department;
    private String currentRole;
    private String company;
    private Integer experienceYears;
    private String skills;
    private String domain;
    private String location;
    private Boolean mentorshipAvailable;
    private Double matchScore;
    private String reason;
    
    public static RecommendationDTO from(Alumni alumni, Double score, String reason) {
        RecommendationDTO dto = new RecommendationDTO();
        dto.setId(alumni.getId());
        dto.setAlumniId(alumni.getAlumniId());
        dto.setName(alumni.getName());
        dto.setEmail(alumni.getEmail());
        dto.setProfilePic(alumni.getProfilePic());
        dto.setGraduationYear(alumni.getGraduationYear());
        dto.setDepartment(alumni.getDepartment());
        dto.setCurrentRole(alumni.getCurrentRole());
        dto.setCompany(alumni.getCompany());
        dto.setExperienceYears(alumni.getExperienceYears());
        dto.setSkills(alumni.getSkills());
        dto.setDomain(alumni.getDomain());
        dto.setLocation(alumni.getLocation());
        dto.setMentorshipAvailable(alumni.getMentorshipAvailable());
        dto.setMatchScore(score);
        dto.setReason(reason);
        return dto;
    }
}
