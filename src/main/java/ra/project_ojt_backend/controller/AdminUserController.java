package ra.project_ojt_backend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ra.project_ojt_backend.model.dto.response.ApiResponse;
import ra.project_ojt_backend.model.dto.response.PageResponse;
import ra.project_ojt_backend.model.dto.response.UserResponse;
import ra.project_ojt_backend.service.AdminUserService;

import java.time.LocalDateTime;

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
        return ApiResponse.<PageResponse<UserResponse>>builder()
                .status(200)
                .message("Lấy danh sách người dùng thành công")
                .data(userService.getPageUsers(page, size, sort, direction))
                .timestamp(LocalDateTime.now())
                .build();
    }
}
