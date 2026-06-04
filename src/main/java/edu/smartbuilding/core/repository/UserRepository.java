package edu.smartbuilding.core.repository;

import edu.smartbuilding.core.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username); // Phục vụ cơ chế đăng nhập và xác thực JWT của Spring Security
}