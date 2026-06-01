package com.camerounaventure.module.user.repository;

import com.camerounaventure.module.user.entity.User;
import com.camerounaventure.shared.enums.RoleName;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, String> {
    Optional<User> findByEmail(String email);
    Optional<User> findByEmailVerificationToken(String token);
    Optional<User> findByResetPasswordToken(String token);
    boolean existsByEmail(String email);
    boolean existsByRoleName(RoleName roleName);
    Page<User> findAllByRoleName(RoleName name, Pageable pageable);
}
