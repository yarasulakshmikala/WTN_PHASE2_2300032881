package com.example.collegeenrollment.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.collegeenrollment.entity.Course;
import com.example.collegeenrollment.entity.Department;
import com.example.collegeenrollment.entity.Student;
import com.example.collegeenrollment.entity.StudentProfile;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
class JpaRelationshipsTest {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void persistsOneToOneOneToManyAndManyToManyAssociations() {
        Department department = departmentRepository.save(new Department("Computer Science", "CSE"));
        Course course = courseRepository.save(new Course("Spring Data JPA", "JPA101", 4));
        Student student = new Student("Asha Rao", "asha@example.com", department);
        student.setProfile(new StudentProfile(
                "555-0101", "12 Main Street", LocalDate.of(2002, 5, 10)));
        student.enrollIn(course);
        studentRepository.saveAndFlush(student);

        Long studentId = student.getId();
        Long courseId = course.getId();
        Long profileId = student.getProfile().getId();
        entityManager.clear();

        Student persisted = studentRepository.findById(studentId).orElseThrow();
        assertEquals("CSE", persisted.getDepartment().getCode());
        assertEquals("555-0101", persisted.getProfile().getPhoneNumber());
        assertEquals(studentId, persisted.getProfile().getStudent().getId());
        assertEquals(1, studentRepository.findByDepartment_Id(department.getId()).size());
        assertEquals(studentId, studentRepository.findByCourses_Id(courseId).getFirst().getId());

        Department loadedDepartment = departmentRepository.findById(department.getId()).orElseThrow();
        assertEquals(1, loadedDepartment.getStudents().size());
        Course loadedCourse = courseRepository.findById(courseId).orElseThrow();
        assertTrue(loadedCourse.getStudents().stream().anyMatch(enrolled -> enrolled.getId().equals(studentId)));
        assertNotNull(entityManager.find(StudentProfile.class, profileId));

        Student managedStudent = studentRepository.findById(studentId).orElseThrow();
        Course managedCourse = courseRepository.findById(courseId).orElseThrow();
        managedStudent.removeCourse(managedCourse);
        studentRepository.saveAndFlush(managedStudent);
        assertFalse(studentRepository.findByCourses_Id(courseId).stream()
                .anyMatch(enrolled -> enrolled.getId().equals(studentId)));
    }
}
