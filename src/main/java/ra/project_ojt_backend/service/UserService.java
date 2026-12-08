package ra.project_ojt_backend.service;

import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ra.project_ojt_backend.exception.ConflictException;
import ra.project_ojt_backend.exception.ResourceNotFoundException;
import ra.project_ojt_backend.model.dto.request.UserRegisterRequest;
import ra.project_ojt_backend.model.dto.request.UserSignInRequest;
import ra.project_ojt_backend.model.dto.response.UserRegisterResponse;
import ra.project_ojt_backend.model.dto.response.UserSignInResponse;
import ra.project_ojt_backend.model.entity.Role;
import ra.project_ojt_backend.model.entity.User;
import ra.project_ojt_backend.repository.RoleRepository;
import ra.project_ojt_backend.repository.UserRepository;
import ra.project_ojt_backend.security.UserDetailCustom;
import ra.project_ojt_backend.security.jwt.JwtProvider;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;
    private final AuthenticationManager authenticationManager;
    private final JwtProvider jwtProvider;

    //đăng ký tài khoản user
    public UserRegisterResponse userRegister(UserRegisterRequest userRegisterRequest) {
        if(userRepository.existsByUsername(userRegisterRequest.getUsername())) {
            throw new ConflictException("Username đã tồn tại");
        }
        if(userRepository.existsByEmail(userRegisterRequest.getEmail())) {
            throw new ConflictException("Email đã tồn tại");
        }
        if(userRepository.existsByPhone(userRegisterRequest.getPhone())) {
            throw new ConflictException("Số điện thoại đã tồn tại");
        }

        Role userRole = roleRepository.findByRoleName("ROLE_USER").orElseThrow(()
                -> new ResourceNotFoundException("Không tìm thấy quyền ROLE_USER")
        );

        User user = User.builder()
                .username(userRegisterRequest.getUsername())
                .email(userRegisterRequest.getEmail())
                .password(passwordEncoder.encode(userRegisterRequest.getPassword()))
                .address(userRegisterRequest.getAddress())
                .phone(userRegisterRequest.getPhone())
                .fullName(userRegisterRequest.getFullName())
                .status(true)
                .isDeleted(false)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .roles(new HashSet<>(Set.of(userRole)))
                .build();

        User newUser = userRepository.save(user);

        return UserRegisterResponse.builder()
                .username(newUser.getUsername())
                .fullName(newUser.getFullName())
                .address(newUser.getAddress())
                .createdAt(newUser.getCreatedAt())
                .build();
    }

    // đăng nhập
    public UserSignInResponse userSignIn(UserSignInRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        UserDetailCustom userDetail = (UserDetailCustom) authentication.getPrincipal();
        Set<String> roles = userDetail.getGrantedAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        String token = jwtProvider.generateToken(userDetail.getUsername());

        return UserSignInResponse.builder()
                .username(userDetail.getUsername())
                .roles(roles)
                .token(token)
                .build();
    }
}
