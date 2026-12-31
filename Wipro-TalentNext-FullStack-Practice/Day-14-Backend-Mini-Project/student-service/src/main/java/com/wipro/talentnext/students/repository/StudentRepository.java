package com.wipro.talentnext.students.repository;

import com.wipro.talentnext.students.domain.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Long> {
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    @Query("""
            select s from Student s
            where (:name is null or lower(s.name) like lower(concat('%', :name, '%')))
              and (:email is null or lower(s.email) like lower(concat('%', :email, '%')))
              and (:department is null or lower(s.department) like lower(concat('%', :department, '%')))
            order by s.id
            """)
    List<Student> search(@Param("name") String name, @Param("email") String email,
                         @Param("department") String department);
}
