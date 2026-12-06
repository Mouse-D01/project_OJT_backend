package ra.project_ojt_backend.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ra.project_ojt_backend.model.entity.Role;
import ra.project_ojt_backend.model.entity.User;
import ra.project_ojt_backend.repository.RoleRepository;
import ra.project_ojt_backend.repository.UserRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        Role adminRole = createRoleIfNotFound("ROLE_ADMIN");
        Role userRole = createRoleIfNotFound("ROLE_USER");
        createRoleIfNotFound("ROLE_MANAGER");

        if (userRepository.findByUsername("admin") == null) {
            User admin = User.builder()
                    .username("admin")
                    .email("admin@gmail.com")
                    .fullName("Administrator")
                    .password(passwordEncoder.encode("admin123"))
                    .phone("0900000001")
                    .address("Ha Noi")
                    .status(true)
                    .isDeleted(false)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .roles(new HashSet<>(Set.of(adminRole)))
                    .build();
            userRepository.save(admin);
        }

        if (userRepository.findByUsername("user1") == null) {
            User user = User.builder()
                    .username("user1")
                    .email("user1@gmail.com")
                    .fullName("Test User")
                    .password(passwordEncoder.encode("user123"))
                    .phone("0900000002")
                    .address("Ha Noi")
                    .status(true)
                    .isDeleted(false)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .roles(new HashSet<>(Set.of(userRole)))
                    .build();
            userRepository.save(user);
        }
    }

    private Role createRoleIfNotFound(String roleName) {
        return roleRepository.findByRoleName(roleName)
                .orElseGet(() -> roleRepository.save(
                        Role.builder().roleName(roleName).build()
                ));
    }
}