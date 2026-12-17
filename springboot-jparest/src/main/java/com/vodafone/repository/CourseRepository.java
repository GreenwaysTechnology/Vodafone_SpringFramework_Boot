package com.vodafone.repository;

import com.vodafone.entity.Course;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

    // Load each course's students in the same query (via the join table) instead of one query per course.
    @Override
    @EntityGraph(attributePaths = "students")
    List<Course> findAll();

    @Override
    @EntityGraph(attributePaths = "students")
    Optional<Course> findById(Long id);

    boolean existsByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCaseAndIdNot(String code, Long id);
}
