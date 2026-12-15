package ra.project_ojt_backend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ra.project_ojt_backend.model.dto.response.ApiResponse;
import ra.project_ojt_backend.model.dto.response.PageResponse;
import ra.project_ojt_backend.model.dto.response.UserResponse;
import ra.project_ojt_backend.service.AdminUserService;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/admin/users")
@RequiredArgsConstructor
public class AdminUserController {
    private final AdminUserService userService;

    // Lấy ra danh sách người dùng  (phân trang và sắp xếp)
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<PageResponse<UserResponse>> findPageUsers(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "sort", defaultValue = "userId") String sort,
            @RequestParam(name = "direction", defaultValue = "asc") String direction
    ) {
        if(page < 0) {
            page = 0;
        }
        if(size < 1 || size > 100) {
            size = 10;
        }

        List<String> allowedSortFields = Arrays.asList("userId", "username", "fullName", "status",
                "address", "createdAt", "updatedAt", "isDeleted");

        if(!allowedSortFields.contains(sort)) {
            sort = "userId";
        }
        Sort.Direction sortDirection = "asc".equalsIgnoreCase(direction)
                ? Sort.Direction.ASC : Sort.Direction.DESC;

        Sort sortBy = Sort.by(sortDirection, sort);
        Pageable pageable = PageRequest.of(page, size, sortBy);

        return ApiResponse.<PageResponse<UserResponse>>builder()
                .status(200)
                .message("Lấy danh sách người dùng thành công")
                .data(userService.getPageUsers(pageable))
                .timestamp(LocalDateTime.now())
                .build();
    }
}
