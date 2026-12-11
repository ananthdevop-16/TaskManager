package com.TaskManagement.TaskManager.Repository;

import com.TaskManagement.TaskManager.Model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    private User newUser(String username, String email) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword("secret1");
        return user;
    }

    @Test
    void save_assignsIdAndTimestamps() {
        User saved = userRepository.saveAndFlush(newUser("alice", "alice@x.com"));

        assertNotNull(saved.getUserId());
        assertNotNull(saved.getCreatedAt());
        assertTrue(userRepository.findById(saved.getUserId()).isPresent());
    }

    @Test
    void existsByEmail_trueWhenPresent() {
        userRepository.saveAndFlush(newUser("alice", "alice@x.com"));

        assertTrue(userRepository.existsByEmail("alice@x.com"));
    }

    @Test
    void existsByEmail_falseWhenAbsent() {
        userRepository.saveAndFlush(newUser("alice", "alice@x.com"));

        assertFalse(userRepository.existsByEmail("nobody@x.com"));
    }

    @Test
    void duplicateEmail_violatesUniqueConstraint() {
        userRepository.saveAndFlush(newUser("alice", "same@x.com"));

        assertThrows(DataIntegrityViolationException.class,
                () -> userRepository.saveAndFlush(newUser("bob", "same@x.com")));
    }
}