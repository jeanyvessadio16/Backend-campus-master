package com.campusmaster.domain.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * Entité représentant un étudiant
 */
@Entity
@Table(name = "students")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class Student extends User {
    
    @Column(unique = true, length = 50)
    private String studentNumber;
    
    @Column(length = 100)
    private String department;
    
    @Column(length = 50)
    private String level;  // Ex: Master 2
    
    @Column(length = 100)
    private String specialization;
}
