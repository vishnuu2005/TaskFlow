package com.taskflow.repository;

import com.taskflow.entity.Role;
import com.taskflow.entity.Task;
import com.taskflow.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class TaskRepositoryTest {

    @Autowired private TaskRepository taskRepository;
    @Autowired private UserRepository userRepository;

    @Test
    void findByUserId_ReturnsSavedTasks() {
        User user = new User();
        user.setName("Repo Tester");
        user.setEmail("repotest@taskflow.com");
        user.setPassword("hashedpw");
        user.setRole(Role.STUDENT);
        user = userRepository.save(user);

        Task task = new Task();
        task.setTitle("JPA Test Task");
        task.setPriority("HIGH");
        task.setDueDate(LocalDate.now().plusDays(2));
        task.setUser(user);
        taskRepository.save(task);

        List<Task> found = taskRepository.findByUser_Id(user.getId());
        assertEquals(1, found.size());
        assertEquals("JPA Test Task", found.get(0).getTitle());
    }
}
