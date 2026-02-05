package com.campusmaster.infrastructure.config;

import com.campusmaster.domain.entities.Role;
import com.campusmaster.domain.enums.RoleType;
import com.campusmaster.domain.repositories.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Initialisation des données de base au démarrage de l'application
 */
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    
    private final RoleRepository roleRepository;
    
    @Override
    public void run(String... args) throws Exception {
        // Initialiser les rôles s'ils n'existent pas
        if (roleRepository.count() == 0) {
            Role studentRole = new Role();
            studentRole.setName(RoleType.ROLE_STUDENT);
            studentRole.setDescription("Rôle pour les étudiants");
            roleRepository.save(studentRole);
            
            Role teacherRole = new Role();
            teacherRole.setName(RoleType.ROLE_TEACHER);
            teacherRole.setDescription("Rôle pour les enseignants");
            roleRepository.save(teacherRole);
            
            Role adminRole = new Role();
            adminRole.setName(RoleType.ROLE_ADMIN);
            adminRole.setDescription("Rôle pour les administrateurs");
            roleRepository.save(adminRole);
            
            System.out.println("✅ Rôles initialisés avec succès");
        }
    }
}
