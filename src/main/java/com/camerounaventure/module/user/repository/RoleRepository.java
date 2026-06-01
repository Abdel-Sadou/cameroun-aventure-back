package com.camerounaventure.module.user.repository;

import com.camerounaventure.module.user.entity.Role;
import com.camerounaventure.shared.enums.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(RoleName name);
    boolean existsByName(RoleName name);
}
