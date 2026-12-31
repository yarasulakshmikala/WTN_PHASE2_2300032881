package com.wipro.talentnext.students.repository;

import com.wipro.talentnext.students.domain.Student;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
class StudentRepositoryTest {
    @Autowired StudentRepository repository;

    @Test
    void persistsStudentsAndSearchesCaseInsensitively() {
        repository.save(new Student("Asha Rao", "asha@example.test", "Computing", null, null));
        List<Student> found = repository.search("asha", null, null);
        assertThat(found).hasSize(1);
        assertThat(found.get(0).getEmail()).isEqualTo("asha@example.test");
    }
}
