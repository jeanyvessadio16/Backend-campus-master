package com.campusmaster.domain.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * Entité représentant un enseignant
 */
@Entity
@Table(name = "teachers")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class Teacher extends User {
    
    @Column(length = 100)
    private String title;  // Ex: Professeur, Maître de conférences
    
    @Column(length = 100)
    private String department;
    
    @Column(length = 100)
    private String specialization;
    
    @Column(columnDefinition = "TEXT")
    private String bio;
}
