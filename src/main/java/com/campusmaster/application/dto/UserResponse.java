package com.campusmaster.application.dto;

import com.campusmaster.domain.enums.RoleType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * DTO pour la réponse utilisateur
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponse {
    
    private Long id;
    private String email;
    private String firstName;
    private String lastName;
    private String phone;
    private String avatar;
    private Set<RoleType> roles;
    private Boolean enabled;
    private LocalDateTime createdAt;
    private LocalDateTime lastLoginAt;
    
    // Champs spécifiques pour les étudiants
    private String studentNumber;
    private String department;
    private String level;
    private String specialization;
    
    // Champs spécifiques pour les enseignants
    private String title;
    private String bio;
    
    // Champs spécifiques pour les admins
    private String position;
}
