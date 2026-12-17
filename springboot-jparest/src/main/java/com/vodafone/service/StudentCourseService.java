package com.vodafone.service;

import com.vodafone.entity.Course;
import com.vodafone.entity.Student;
import com.vodafone.exception.DuplicateResourceException;
import com.vodafone.exception.ResourceNotFoundException;
import com.vodafone.repository.CourseRepository;
import com.vodafone.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class StudentCourseService {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    public StudentCourseService(StudentRepository studentRepository, CourseRepository courseRepository) {
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
    }

    // ---------- students ----------

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public Student getStudentById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student", id));
    }

    @Transactional
    public Student createStudent(Student student) {
        if (studentRepository.existsByEmailIgnoreCase(student.getEmail())) {
            throw new DuplicateResourceException("A student with email " + student.getEmail() + " already exists");
        }
        student.setId(null);
        return studentRepository.save(student);
    }

    @Transactional
    public Student updateStudent(Long id, Student student) {
        Student existing = getStudentById(id);
        if (studentRepository.existsByEmailIgnoreCaseAndIdNot(student.getEmail(), id)) {
            throw new DuplicateResourceException("A student with email " + student.getEmail() + " already exists");
        }
        existing.setName(student.getName());
        existing.setEmail(student.getEmail());
        return existing;
    }

    /** Student is the owning side, so Hibernate removes its join-table rows automatically. */
    @Transactional
    public void deleteStudent(Long id) {
        studentRepository.delete(getStudentById(id));
    }

    // ---------- courses ----------

    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    public Course getCourseById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course", id));
    }

    @Transactional
    public Course createCourse(Course course) {
        if (courseRepository.existsByCodeIgnoreCase(course.getCode())) {
            throw new DuplicateResourceException("A course with code " + course.getCode() + " already exists");
        }
        course.setId(null);
        return courseRepository.save(course);
    }

    @Transactional
    public Course updateCourse(Long id, Course course) {
        Course existing = getCourseById(id);
        if (courseRepository.existsByCodeIgnoreCaseAndIdNot(course.getCode(), id)) {
            throw new DuplicateResourceException("A course with code " + course.getCode() + " already exists");
        }
        existing.setCode(course.getCode());
        existing.setTitle(course.getTitle());
        existing.setCredits(course.getCredits());
        return existing;
    }

    /**
     * Course is the INVERSE side, so its join-table rows are not removed automatically:
     * unenroll every student first (through the owning side), then delete the course.
     */
    @Transactional
    public void deleteCourse(Long id) {
        Course course = getCourseById(id);
        for (Student student : new ArrayList<>(course.getStudents())) {
            student.removeCourse(course);
        }
        courseRepository.delete(course);
    }

    // ---------- enrollment (the many-to-many link) ----------

    /** Enrolls a student in a course. Enrolling twice has no extra effect (Set). */
    @Transactional
    public Student enroll(Long studentId, Long courseId) {
        Student student = getStudentById(studentId);
        Course course = getCourseById(courseId);
        student.addCourse(course); // inserts a row into student_courses on commit
        return student;
    }

    @Transactional
    public Student unenroll(Long studentId, Long courseId) {
        Student student = getStudentById(studentId);
        Course course = getCourseById(courseId);
        if (!student.getCourses().contains(course)) {
            throw new ResourceNotFoundException("Enrollment",
                    "Student " + studentId + " is not enrolled in course " + courseId);
        }
        student.removeCourse(course); // deletes the row from student_courses on commit
        return student;
    }
}
