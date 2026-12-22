package ra.project_ojt_backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ra.project_ojt_backend.exception.BadRequestException;
import ra.project_ojt_backend.exception.ConflictException;
import ra.project_ojt_backend.exception.ResourceNotFoundException;
import ra.project_ojt_backend.model.dto.request.UserInformationUpdateRequest;
import ra.project_ojt_backend.model.dto.response.UserInformationResponse;
import ra.project_ojt_backend.model.entity.User;
import ra.project_ojt_backend.repository.UserRepository;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class UserAccountService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Thông tin tài khoản người dùng
    public UserInformationResponse getUserInformation(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() ->
                new ResourceNotFoundException("Không tìm thấy thông tin người dùng với id " + userId));

        return UserInformationResponse.builder()
                .userId(userId)
                .userName(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .status(user.getStatus() == true ? "Active" : "Block")
                .avatar(user.getAvatar())
                .phone(user.getPhone())
                .address(user.getAddress())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    // Cập nhật thông tin người dùng
    public UserInformationResponse updateUserInformation(Long userId, UserInformationUpdateRequest userUpdateRequest) {
        User user = userRepository.findById(userId).orElseThrow(() ->
                new ResourceNotFoundException("Không tìm thấy thông tin người dùng với id " + userId));

        if(userRepository.existsByUsernameAndUserIdNot(userUpdateRequest.getUsername(),  userId)) {
            throw new ConflictException("Đã tồn tại username " +  userUpdateRequest.getUsername());
        }
        if(userRepository.existsByEmailAndUserIdNot(userUpdateRequest.getEmail(),  userId)) {
            throw new ConflictException("Email đã tồn tại");
        }
        if(userRepository.existsByPhoneAndUserIdNot(userUpdateRequest.getPhone(),  userId)) {
            throw new ConflictException("Số điện thoại đã được sử dụng");
        }

        user.setUsername(userUpdateRequest.getUsername());
        user.setFullName(userUpdateRequest.getFullName());
        user.setEmail(userUpdateRequest.getEmail());
        user.setAvatar(userUpdateRequest.getAvatar());
        user.setPhone(userUpdateRequest.getPhone());
        user.setAddress(userUpdateRequest.getAddress());
        user.setUpdatedAt(LocalDateTime.now());

        User updatedUser = userRepository.save(user);

        return UserInformationResponse.builder()
                .userId(userId)
                .userName(updatedUser.getUsername())
                .email(updatedUser.getEmail())
                .fullName(updatedUser.getFullName())
                .status(updatedUser.getStatus() == true ? "Active" : "Block")
                .avatar(updatedUser.getAvatar())
                .phone(updatedUser.getPhone())
                .address(updatedUser.getAddress())
                .createdAt(updatedUser.getCreatedAt())
                .updatedAt(updatedUser.getUpdatedAt())
                .build();
    }

    // Thay đổi mật khẩu (payload : oldPass, newPass, confirmNewPass)
    public void userChangePassword(Long userId, String oldPassword, String newPassword) {
        User user = userRepository.findById(userId).orElseThrow(() ->
                new ResourceNotFoundException("Không tìm thấy người dùng với id " +  userId));
        if(passwordEncoder.matches(oldPassword, user.getPassword())) {
            user.setPassword(passwordEncoder.encode(newPassword));
            userRepository.save(user);
        } else {
            throw new BadRequestException("Mật khẩu cũ không chính xác");
        }
    }
}
