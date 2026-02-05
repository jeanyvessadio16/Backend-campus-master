package com.campusmaster.application.dto;

import com.campusmaster.domain.enums.RoleType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO pour la demande d'inscription
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {
    
    @NotBlank(message = "L'email est obligatoire")
    @Email(message = "Format d'email invalide")
    private String email;
    
    @NotBlank(message = "Le mot de passe est obligatoire")
    @Size(min = 6, message = "Le mot de passe doit contenir au moins 6 caractères")
    private String password;
    
    @NotBlank(message = "Le prénom est obligatoire")
    private String firstName;
    
    @NotBlank(message = "Le nom est obligatoire")
    private String lastName;
    
    private String phone;
    
    @NotNull(message = "Le rôle est obligatoire")
    private RoleType role;
    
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
