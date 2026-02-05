package com.campusmaster.domain.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * Entité représentant un administrateur
 */
@Entity
@Table(name = "admins")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class Admin extends User {
    
    @Column(length = 100)
    private String position;  // Ex: Directeur pédagogique, Responsable administratif
    
    @Column(length = 100)
    private String department;
}
