package com.camerounaventure.config;

import com.camerounaventure.module.user.entity.Role;
import com.camerounaventure.module.user.entity.User;
import com.camerounaventure.module.user.repository.RoleRepository;
import com.camerounaventure.module.user.repository.UserRepository;
import com.camerounaventure.shared.enums.RoleName;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements ApplicationRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) {
        initRoles();
        initSuperAdmin();
    }

    private void initRoles() {
        Arrays.stream(RoleName.values()).forEach(roleName -> {
            if (!roleRepository.existsByName(roleName)) {
                roleRepository.save(new Role(roleName));
                log.info("Rôle créé : {}", roleName);
            }
        });
    }

    private void initSuperAdmin() {
        if (!userRepository.existsByRoleName(RoleName.SUPER_ADMIN)) {
            Role superAdminRole = roleRepository.findByName(RoleName.SUPER_ADMIN)
                    .orElseThrow(() -> new IllegalStateException("Rôle SUPER_ADMIN introuvable"));

            User admin = new User();
            admin.setFirstName("Admin");
            admin.setLastName("System");
            admin.setEmail("admin@camerounaventure.com");
            admin.setPassword(passwordEncoder.encode("Admin@2026"));
            admin.setRole(superAdminRole);
            admin.setEnabled(true);
            admin.setEmailVerified(true);

            userRepository.save(admin);
            log.info("Compte SUPER_ADMIN créé : admin@camerounaventure.com");
        }
    }
}
