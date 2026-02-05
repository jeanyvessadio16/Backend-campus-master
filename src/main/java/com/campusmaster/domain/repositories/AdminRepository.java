package com.campusmaster.domain.repositories;

import com.campusmaster.domain.entities.Admin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository pour l'entité Admin
 */
@Repository
public interface AdminRepository extends JpaRepository<Admin, Long> {
}
