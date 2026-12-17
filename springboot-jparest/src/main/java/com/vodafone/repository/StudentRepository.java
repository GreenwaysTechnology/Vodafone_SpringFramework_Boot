package com.vodafone.repository;

import com.vodafone.entity.Student;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    // Load each student's courses in the same query (via the join table) instead of one query per student.
    @Override
    @EntityGraph(attributePaths = "courses")
    List<Student> findAll();

    @Override
    @EntityGraph(attributePaths = "courses")
    Optional<Student> findById(Long id);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
}
