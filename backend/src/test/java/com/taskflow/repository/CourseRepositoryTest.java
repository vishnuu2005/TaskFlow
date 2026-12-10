package com.taskflow.repository;

import com.taskflow.entity.Course;
import com.taskflow.entity.Role;
import com.taskflow.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class CourseRepositoryTest {

    @Autowired private CourseRepository courseRepository;
    @Autowired private UserRepository userRepository;

    @Test
    void saveCourse_PersistsWithTeacher() {
        User teacher = new User();
        teacher.setName("Prof");
        teacher.setEmail("prof.repo@taskflow.com");
        teacher.setPassword("hashed");
        teacher.setRole(Role.TEACHER);
        teacher = userRepository.save(teacher);

        Course course = new Course("Distributed Systems", "CS401", "Consensus & Raft", teacher);
        Course saved = courseRepository.save(course);

        assertNotNull(saved.getId());
        assertEquals("CS401", saved.getCode());
    }
}
