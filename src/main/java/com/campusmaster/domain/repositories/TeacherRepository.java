package com.campusmaster.domain.repositories;

import com.campusmaster.domain.entities.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository pour l'entité Teacher
 */
@Repository
public interface TeacherRepository extends JpaRepository<Teacher, Long> {
}
