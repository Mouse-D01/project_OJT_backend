package ra.project_ojt_backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ra.project_ojt_backend.exception.ConflictException;
import ra.project_ojt_backend.exception.ResourceNotFoundException;
import ra.project_ojt_backend.model.dto.request.UserRegisterRequest;
import ra.project_ojt_backend.model.dto.response.UserRegisterResponse;
import ra.project_ojt_backend.model.entity.Role;
import ra.project_ojt_backend.model.entity.User;
import ra.project_ojt_backend.repository.RoleRepository;
import ra.project_ojt_backend.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;

    //đăng ký user
    public UserRegisterResponse userSignUp(UserRegisterRequest userSignUpRequest) {
        if(userRepository.existsByUsername(userSignUpRequest.getUsername())) {
            throw new ConflictException("Username đã tồn tại");
        }
        if(userRepository.existsByEmail(userSignUpRequest.getEmail())) {
            throw new ConflictException("Email đã tồn tại");
        }

        Role userRole = roleRepository.findByRoleName("ROLE_USER").orElseThrow(()
                -> new ResourceNotFoundException("Không tìm thấy quyền ROLE_USER")
        );

        User user = User.builder()
                .username(userSignUpRequest.getUsername())
                .email(userSignUpRequest.getEmail())
                .password(passwordEncoder.encode(userSignUpRequest.getPassword()))
                .address(userSignUpRequest.getAddress())
                .phone(userSignUpRequest.getPhone())
                .fullName(userSignUpRequest.getFullName())
                .status(true)
                .isDeleted(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .roles(Set.of(userRole))
                .build();

        User newUser = userRepository.save(user);

        return UserRegisterResponse.builder()
                .username(newUser.getUsername())
                .fullName(newUser.getFullName())
                .address(newUser.getAddress())
                .createdAt(newUser.getCreatedAt())
                .build();
    }
}
