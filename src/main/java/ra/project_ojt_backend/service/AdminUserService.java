package ra.project_ojt_backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ra.project_ojt_backend.model.dto.response.PageResponse;
import ra.project_ojt_backend.model.dto.response.UserResponse;
import ra.project_ojt_backend.model.entity.Role;
import ra.project_ojt_backend.model.entity.User;
import ra.project_ojt_backend.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class AdminUserService {
    private final UserRepository userRepository;

    // Lấy ra danh sách người dùng  (phân trang và sắp xếp)
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getPageUsers(int page, int size, String sort, String direction) {
        Sort.Direction sortDirection = "asc".equalsIgnoreCase(direction) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Sort sortBy =  Sort.by(sortDirection, sort);
        Pageable pageable = PageRequest.of(page, size, sortBy);

        Page<UserResponse>  users = userRepository.findAll(pageable).map(this::toUserResponse);
        return PageResponse.<UserResponse>builder()
                .content(users.getContent())
                .pageNumber(users.getNumber())
                .size(users.getSize())
                .totalElements(users.getTotalElements())
                .totalPages(users.getTotalPages())
                .first(users.isFirst())
                .last(users.isLast())
                .build();
    }

    // map user sang userResponse
    private UserResponse toUserResponse(User user) {
        return UserResponse.builder()
                .userId(user.getUserId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .status(user.getStatus())
                .avatar(user.getAvatar())
                .phone(user.getPhone())
                .address(user.getAddress())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .isDeleted(user.getIsDeleted())
                .roles(user.getRoles().stream().map(Role::getRoleName).toList())
                .build();
    }
}
