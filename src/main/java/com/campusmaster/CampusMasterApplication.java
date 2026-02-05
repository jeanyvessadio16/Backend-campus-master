package com.campusmaster;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Classe principale de l'application CampusMaster
 * Plateforme pédagogique avancée pour étudiants de Master 2
 */
@SpringBootApplication
@EnableJpaAuditing
public class CampusMasterApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(CampusMasterApplication.class, args);
    }
}
