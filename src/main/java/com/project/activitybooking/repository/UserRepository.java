package com.project.activitybooking.repository;

import com.project.activitybooking.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    // 按用户名查用户
    Optional<User> findByUsername(String username);
}
