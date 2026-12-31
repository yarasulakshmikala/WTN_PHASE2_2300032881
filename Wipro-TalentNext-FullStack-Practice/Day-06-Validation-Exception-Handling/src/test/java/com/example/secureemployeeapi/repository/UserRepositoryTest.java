package com.example.secureemployeeapi.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.secureemployeeapi.entity.UserAccount;
import com.example.secureemployeeapi.entity.UserRole;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void savesUserRoleAndCreationTime() {
        UserAccount saved = userRepository.saveAndFlush(
                new UserAccount("asha", "asha@example.com", "$2a$hashed-value", UserRole.USER));

        assertTrue(saved.getId() > 0);
        assertNotNull(saved.getCreatedAt());
        assertEquals(UserRole.USER, userRepository.findByUsernameIgnoreCase("ASHA").orElseThrow().getRole());
    }
}
