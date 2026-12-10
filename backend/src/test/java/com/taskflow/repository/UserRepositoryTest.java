package com.taskflow.repository;

import com.taskflow.entity.Role;
import com.taskflow.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class UserRepositoryTest {

    @Autowired private UserRepository userRepository;

    @Test
    void findByEmailAndCountByRole_WorkCorrectly() {
        User user = new User();
        user.setName("Alice");
        user.setEmail("alice.repo@taskflow.com");
        user.setPassword("hashed");
        user.setRole(Role.TEACHER);
        userRepository.save(user);

        assertTrue(userRepository.findByEmail("alice.repo@taskflow.com").isPresent());
        assertTrue(userRepository.countByRole(Role.TEACHER) >= 1);
    }
}
